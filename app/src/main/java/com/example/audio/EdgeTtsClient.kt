package com.example.audio

import android.util.Log
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okio.ByteString
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.URLEncoder
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private const val TAG = "EdgeTtsClient"

/**
 * Thrown when Microsoft Edge's direct WebSocket refuses the handshake with HTTP 403
 * (e.g. Microsoft enforcing Sec-MS-GEC v2 / anti-abuse validation on direct client requests).
 */
class EdgeTtsForbiddenException(message: String) : IllegalStateException(message)

/**
 * Native Kotlin client for Microsoft Edge Neural TTS producing compact, crystal-clear MP3 files.
 *
 * Supports:
 * 1. Custom intermediary HTTP proxy API (recommended for guaranteed 100% uptime):
 *    - GET template URLs containing `{text}` and `{voice}`
 *    - GET query endpoints accepting `?text=...&voice=...&rate=...&pitch=...`
 *    - POST OpenAI-compatible `edge-tts` proxy endpoints (e.g. `/v1/audio/speech`)
 * 2. Direct Microsoft Edge Read Aloud WebSocket (`ar-EG-ShakirNeural`, `ar-SA-HamedNeural`, `en-US-*`)
 *    with `MUID` cookie, clock-skew correction, secondary endpoint fallback, and a 403 cooldown
 *    circuit-breaker to prevent repeated failed requests and log spam.
 */
class EdgeTtsClient {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val secureRandom = SecureRandom()

    @Volatile
    private var clockSkewSeconds: Long = 0L

    @Volatile
    private var directBlockedUntilMs: Long = 0L

    fun clearDirectCooldown() {
        directBlockedUntilMs = 0L
    }

    /**
     * Synthesizes speech to raw MP3 bytes using either the configured proxy endpoint or direct Edge WebSocket.
     */
    suspend fun synthesizeMp3(
        text: String,
        voiceName: String,
        langCode: String,
        ratePercent: String = "-4%",
        pitchOffset: String = "+0Hz",
        customProxyBaseUrl: String = ""
    ): ByteArray {
        val cleanProxy = customProxyBaseUrl.trim()
        if (cleanProxy.isNotEmpty()) {
            return synthesizeViaProxy(cleanProxy, text, voiceName, ratePercent, pitchOffset)
        }

        val now = System.currentTimeMillis()
        if (now < directBlockedUntilMs) {
            throw EdgeTtsForbiddenException(FORBIDDEN_MESSAGE_AR)
        }

        return synthesizeViaDirectWebSocketWithFallback(
            text = text,
            voiceName = voiceName,
            langCode = langCode,
            ratePercent = ratePercent,
            pitchOffset = pitchOffset
        )
    }

    private fun synthesizeViaProxy(
        baseUrl: String,
        text: String,
        voiceName: String,
        ratePercent: String,
        pitchOffset: String
    ): ByteArray {
        val normalized = baseUrl.trim()
        if (!normalized.startsWith("http://", ignoreCase = true) &&
            !normalized.startsWith("https://", ignoreCase = true)
        ) {
            throw IllegalArgumentException("يجب أن يبدأ رابط الخادم الوسيط بـ http:// أو https://")
        }

        val lowerUrl = normalized.lowercase(Locale.US)
        val isOpenAiSpeechEndpoint = lowerUrl.endsWith("/audio/speech") ||
            lowerUrl.endsWith("/audio/speech/") ||
            lowerUrl.endsWith("/v1/speech")

        val request = if (isOpenAiSpeechEndpoint) {
            val payload = JSONObject().apply {
                put("model", "tts-1")
                put("input", text)
                put("voice", voiceName)
                put("response_format", "mp3")
                put("speed", parseRateToSpeed(ratePercent))
            }.toString()

            Request.Builder()
                .url(normalized)
                .header("Accept", "audio/mpeg, audio/*")
                .post(payload.toRequestBody(jsonMediaType))
                .build()
        } else {
            val url = if (normalized.contains("{text}")) {
                val resolved = normalized
                    .replace("{text}", URLEncoder.encode(text, "UTF-8"))
                    .replace("{voice}", URLEncoder.encode(voiceName, "UTF-8"))
                    .replace("{rate}", URLEncoder.encode(ratePercent, "UTF-8"))
                    .replace("{pitch}", URLEncoder.encode(pitchOffset, "UTF-8"))
                resolved.toHttpUrlOrNull()?.toString()
                    ?: throw IllegalArgumentException("رابط الخادم الوسيط غير صالح.")
            } else {
                val httpUrl = normalized.toHttpUrlOrNull()
                    ?: throw IllegalArgumentException("رابط الخادم الوسيط غير صالح.")
                httpUrl.newBuilder()
                    .addQueryParameter("text", text)
                    .addQueryParameter("voice", voiceName)
                    .addQueryParameter("rate", ratePercent)
                    .addQueryParameter("pitch", pitchOffset)
                    .build()
                    .toString()
            }

            Request.Builder()
                .url(url)
                .header("Accept", "audio/mpeg, audio/*")
                .get()
                .build()
        }

        client.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw IllegalStateException("خطأ من الخادم الوسيط (HTTP ${resp.code})")
            }
            val bytes = resp.body?.bytes()
            if (bytes == null || bytes.size < 128) {
                throw IllegalStateException("لم يُرجع الخادم الوسيط ملف MP3 صالح.")
            }
            return bytes
        }
    }

    private suspend fun synthesizeViaDirectWebSocketWithFallback(
        text: String,
        voiceName: String,
        langCode: String,
        ratePercent: String,
        pitchOffset: String
    ): ByteArray {
        val endpoints = listOf(
            EndpointSpec(
                baseUrl = WSS_PRIMARY_URL,
                tokenParam = "TrustedClientToken",
                origin = EDGE_ORIGIN
            ),
            EndpointSpec(
                baseUrl = WSS_SECONDARY_URL,
                tokenParam = "Ocp-Apim-Subscription-Key",
                origin = EDGE_ORIGIN
            )
        )

        var lastError: Throwable? = null
        var sawForbidden = false

        for (endpoint in endpoints) {
            try {
                val bytes = synthesizeViaWebSocket(
                    endpoint = endpoint,
                    text = text,
                    voiceName = voiceName,
                    langCode = langCode,
                    ratePercent = ratePercent,
                    pitchOffset = pitchOffset,
                    retryOnSkew = true
                )
                directBlockedUntilMs = 0L
                return bytes
            } catch (e: EdgeTtsForbiddenException) {
                sawForbidden = true
                lastError = e
            } catch (e: Throwable) {
                lastError = e
            }
        }

        if (sawForbidden) {
            // Pause direct retries for 5 minutes so the app stays instant without spamming 403 logs
            directBlockedUntilMs = System.currentTimeMillis() + DIRECT_COOLDOWN_MS
            Log.w(TAG, "Direct Edge TTS endpoints returned HTTP 403; pausing direct calls for 5 min.")
            throw EdgeTtsForbiddenException(FORBIDDEN_MESSAGE_AR)
        }

        throw lastError ?: IllegalStateException("تعذّر الاتصال بخدمة Microsoft Edge TTS.")
    }

    private suspend fun synthesizeViaWebSocket(
        endpoint: EndpointSpec,
        text: String,
        voiceName: String,
        langCode: String,
        ratePercent: String,
        pitchOffset: String,
        retryOnSkew: Boolean
    ): ByteArray {
        return try {
            openWebSocketAndCollectMp3(endpoint, text, voiceName, langCode, ratePercent, pitchOffset)
        } catch (e: ClockSkewRetryException) {
            if (retryOnSkew) {
                Log.w(TAG, "Retrying Edge TTS after adjusting clock skew to ${clockSkewSeconds}s")
                synthesizeViaWebSocket(endpoint, text, voiceName, langCode, ratePercent, pitchOffset, retryOnSkew = false)
            } else {
                throw EdgeTtsForbiddenException(FORBIDDEN_MESSAGE_AR)
            }
        }
    }

    private suspend fun openWebSocketAndCollectMp3(
        endpoint: EndpointSpec,
        text: String,
        voiceName: String,
        langCode: String,
        ratePercent: String,
        pitchOffset: String
    ): ByteArray = suspendCancellableCoroutine { cont ->
        val connectionId = UUID.randomUUID().toString().replace("-", "")
        val requestId = UUID.randomUUID().toString().replace("-", "")
        val secMsGec = generateSecMsGec(clockSkewSeconds)
        val muid = generateMuid()
        val wssUrl = "${endpoint.baseUrl}?${endpoint.tokenParam}=$TRUSTED_CLIENT_TOKEN" +
            "&Sec-MS-GEC=$secMsGec" +
            "&Sec-MS-GEC-Version=$SEC_MS_GEC_VERSION" +
            "&ConnectionId=$connectionId"

        val request = Request.Builder()
            .url(wssUrl)
            .header("Pragma", "no-cache")
            .header("Cache-Control", "no-cache")
            .header("Origin", endpoint.origin)
            .header("User-Agent", EDGE_USER_AGENT)
            .header("Accept-Encoding", "gzip, deflate, br, zstd")
            .header("Accept-Language", "en-US,en;q=0.9,ar;q=0.8")
            .header("Cookie", "muid=$muid;")
            .build()

        val audioStream = ByteArrayOutputStream()
        var completed = false

        val ws = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                if (completed || !cont.isActive) {
                    webSocket.cancel()
                    return
                }
                updateClockSkew(response.header("Date"))
                val timestamp = httpTimestampNow()

                val configPayload = buildString {
                    append("X-Timestamp:$timestamp\r\n")
                    append("Content-Type:application/json; charset=utf-8\r\n")
                    append("Path:speech.config\r\n\r\n")
                    append(
                        """{"context":{"synthesis":{"audio":{"metadataoptions":{"sentenceBoundaryEnabled":"false","wordBoundaryEnabled":"false"},"outputFormat":"audio-24khz-48kbitrate-mono-mp3"}}}}"""
                    )
                }
                webSocket.send(configPayload)

                val escapedText = escapeXml(text)
                val ssml = buildString {
                    append("<speak version='1.0' xmlns='http://www.w3.org/2001/10/synthesis' xml:lang='$langCode'>")
                    append("<voice name='$voiceName'>")
                    append("<prosody pitch='$pitchOffset' rate='$ratePercent' volume='+0%'>")
                    append(escapedText)
                    append("</prosody>")
                    append("</voice>")
                    append("</speak>")
                }
                val ssmlPayload = buildString {
                    append("X-RequestId:$requestId\r\n")
                    append("Content-Type:application/ssml+xml\r\n")
                    append("X-Timestamp:$timestamp\r\n")
                    append("Path:ssml\r\n\r\n")
                    append(ssml)
                }
                webSocket.send(ssmlPayload)
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                val raw = bytes.toByteArray()
                if (raw.size < 2) return
                val headerLength = ByteBuffer.wrap(raw, 0, 2).order(ByteOrder.BIG_ENDIAN).short.toInt() and 0xFFFF
                val dataOffset = 2 + headerLength
                if (dataOffset <= raw.size) {
                    val headerText = String(raw, 2, headerLength.coerceAtMost(raw.size - 2), Charsets.UTF_8)
                    if (headerText.contains("Path:audio") && dataOffset < raw.size) {
                        audioStream.write(raw, dataOffset, raw.size - dataOffset)
                    }
                }
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (text.contains("Path:turn.end")) {
                    if (!completed) {
                        completed = true
                        webSocket.close(1000, "done")
                        val result = audioStream.toByteArray()
                        if (cont.isActive) {
                            if (result.size >= 128) {
                                cont.resume(result)
                            } else {
                                cont.resumeWithException(IllegalStateException("لم يُستلم صوت MP3 من Microsoft Edge TTS."))
                            }
                        }
                    }
                }
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                // Ignore expected cancellations triggered when switching cards/clips quickly
                if (completed || !cont.isActive) return
                completed = true

                val dateHeader = response?.header("Date")
                val skewChanged = updateClockSkew(dateHeader)
                val code = response?.code

                if (code == 403 && skewChanged) {
                    Log.w(TAG, "Edge TTS returned 403 on ${endpoint.baseUrl}; retrying with updated clock skew.")
                    cont.resumeWithException(ClockSkewRetryException("Clock skew adjusted"))
                } else if (code == 403) {
                    Log.w(TAG, "Edge TTS rejected handshake (HTTP 403) on ${endpoint.baseUrl}.")
                    cont.resumeWithException(EdgeTtsForbiddenException(FORBIDDEN_MESSAGE_AR))
                } else {
                    Log.w(TAG, "Edge TTS WebSocket failed (HTTP $code): ${t.message}")
                    cont.resumeWithException(t)
                }
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                webSocket.close(code, reason)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                if (completed || !cont.isActive) return
                completed = true
                val result = audioStream.toByteArray()
                if (result.size >= 128) {
                    cont.resume(result)
                } else {
                    cont.resumeWithException(IllegalStateException("انتهى الاتصال قبل اكتمال ملف الصوت ($code)."))
                }
            }
        })

        cont.invokeOnCancellation {
            completed = true
            ws.cancel()
        }
    }

    private fun generateSecMsGec(skewSeconds: Long): String {
        val currentSeconds = (System.currentTimeMillis() / 1000L) + skewSeconds
        var ticksSeconds = currentSeconds + WIN_EPOCH
        ticksSeconds -= ticksSeconds % 300L
        val ticks = ticksSeconds * 10_000_000L
        val input = "$ticks$TRUSTED_CLIENT_TOKEN"
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.US_ASCII))
        return digest.joinToString("") { "%02X".format(it) }
    }

    private fun generateMuid(): String {
        val bytes = ByteArray(16)
        secureRandom.nextBytes(bytes)
        return bytes.joinToString("") { "%02X".format(it) }
    }

    private fun parseRateToSpeed(ratePercent: String): Double {
        val numeric = ratePercent.replace("%", "").replace("+", "").trim().toDoubleOrNull() ?: 0.0
        return (1.0 + numeric / 100.0).coerceIn(0.5, 2.0)
    }

    private fun updateClockSkew(dateHeader: String?): Boolean {
        if (dateHeader.isNullOrBlank()) return false
        return try {
            val fmt = SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("GMT")
            }
            val serverMillis = fmt.parse(dateHeader)?.time ?: return false
            val newSkew = (serverMillis - System.currentTimeMillis()) / 1000L
            val changed = kotlin.math.abs(newSkew - clockSkewSeconds) > 60L
            clockSkewSeconds = newSkew
            changed
        } catch (_: Exception) {
            false
        }
    }

    private fun httpTimestampNow(): String {
        val fmt = SimpleDateFormat("EEE MMM dd yyyy HH:mm:ss 'GMT+0000 (Coordinated Universal Time)'", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("GMT")
        return fmt.format(Date())
    }

    private fun escapeXml(input: String): String {
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")
    }

    private data class EndpointSpec(
        val baseUrl: String,
        val tokenParam: String,
        val origin: String
    )

    private class ClockSkewRetryException(message: String) : Exception(message)

    companion object {
        private const val WIN_EPOCH = 11644473600L
        private const val DIRECT_COOLDOWN_MS = 5 * 60 * 1000L
        private const val WSS_PRIMARY_URL =
            "wss://speech.platform.bing.com/consumer/speech/synthesize/readaloud/edge/v1"
        private const val WSS_SECONDARY_URL =
            "wss://api.msedgeservices.com/tts/cognitiveservices/websocket/v1"
        private const val TRUSTED_CLIENT_TOKEN = "6A5AA1D4EAFF4E9FB37E23D68491D6F4"
        private const val CHROMIUM_FULL_VERSION = "143.0.3650.75"
        private const val SEC_MS_GEC_VERSION = "1-$CHROMIUM_FULL_VERSION"
        private const val EDGE_ORIGIN = "chrome-extension://jdiccldimpdaibmpdkjnbmckianbfold"
        private const val EDGE_USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/143.0.0.0 Safari/537.36 Edg/143.0.0.0"
        private const val FORBIDDEN_MESSAGE_AR =
            "رفض خادم Microsoft Edge الاتصال المباشر (HTTP 403). يشتغل الصوت المحلي حالياً مؤقتاً — يمكنك وضع رابط API وسيط (edge-tts) في الإعدادات لتحميل أصوات شاكر وحامد (MP3)."
    }
}
