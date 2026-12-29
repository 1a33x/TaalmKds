package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.io.File
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

private const val TAG = "EdgeAudioManager"
private const val SYNTH_TIMEOUT_MS = 25_000L

/**
 * Microsoft Edge Neural Arabic voices requested for Haya Ya Saghiri:
 * - ar-EG-ShakirNeural (شاكر — دافئ وقريب)
 * - ar-SA-HamedNeural (حامد — هادئ وفخم)
 */
enum class ShakerVoicePersona(
    val voiceId: String,
    val englishVoiceId: String,
    val langCode: String,
    val titleAr: String,
    val subtitleAr: String
) {
    SHAKIR(
        voiceId = "ar-EG-ShakirNeural",
        englishVoiceId = "en-US-GuyNeural",
        langCode = "ar-EG",
        titleAr = "شاكر — دافئ وقريب",
        subtitleAr = "صوت ar-EG-ShakirNeural طبيعي ومشجّع للأطفال"
    ),
    HAMED(
        voiceId = "ar-SA-HamedNeural",
        englishVoiceId = "en-US-AndrewMultilingualNeural",
        langCode = "ar-SA",
        titleAr = "حامد — هادئ وفخم",
        subtitleAr = "صوت ar-SA-HamedNeural وقور وواضح للقصص والدروس"
    )
}

data class VoicePackClip(
    val cacheKeyText: String,
    val textToSpeak: String,
    val isEnglish: Boolean,
    val labelAr: String
)

data class OfflinePackState(
    val isDownloading: Boolean = false,
    val downloadedCount: Int = 0,
    val totalCount: Int = 0,
    val currentLabel: String = "",
    val sizeBytes: Long = 0L,
    val errorMessage: String? = null,
    val completedMessage: String? = null
) {
    val isFullyDownloaded: Boolean get() = totalCount > 0 && downloadedCount >= totalCount
    val progress: Float get() = if (totalCount > 0) (downloadedCount.toFloat() / totalCount).coerceIn(0f, 1f) else 0f
}

/**
 * Dual-language neural audio manager powered by Microsoft Edge TTS (`edge-tts` WebSocket protocol
 * or optional user-supplied HTTP proxy endpoint). Downloads compact `.mp3` clips permanently into
 * `filesDir/edge_voice_pack_v1/` (native Android equivalent of IndexedDB/Cache API) so the entire
 * library plays 100% offline with zero daily quota limits.
 */
class KidsAudioManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val edgeClient = EdgeTtsClient()

    // Persistent app-private MP3 store (never cleared by OS cache eviction)
    private val packDir = File(appContext.filesDir, "edge_voice_pack_v1").apply { mkdirs() }

    private var mediaPlayer: MediaPlayer? = null
    private var activeSpeakJob: Job? = null
    private var downloadPackJob: Job? = null
    private var toneGenerator: ToneGenerator? = null

    // Natural on-device fallback when a clip isn't cached yet & remote Edge TTS is blocked/offline
    private var fallbackTts: TextToSpeech? = null
    private var fallbackReady = false
    private val utteranceCallbacks = ConcurrentHashMap<String, () -> Unit>()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private val _offlinePackState = MutableStateFlow(OfflinePackState())
    val offlinePackState: StateFlow<OfflinePackState> = _offlinePackState.asStateFlow()

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var selectedPersona: ShakerVoicePersona = ShakerVoicePersona.SHAKIR

    @Volatile
    private var _edgeProxyUrl: String = ""
    var edgeProxyUrl: String
        get() = _edgeProxyUrl
        set(value) {
            val cleaned = value.trim()
            if (cleaned != _edgeProxyUrl) {
                _edgeProxyUrl = cleaned
                edgeClient.clearDirectCooldown()
                _lastError.value = null
            }
        }

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 55)
        } catch (_: Exception) {
            toneGenerator = null
        }

        fallbackTts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                fallbackTts?.apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            scope.launch { _isSpeaking.value = true }
                        }

                        override fun onDone(utteranceId: String?) {
                            scope.launch {
                                _isSpeaking.value = false
                                utteranceId?.let { utteranceCallbacks.remove(it)?.invoke() }
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            scope.launch {
                                _isSpeaking.value = false
                                utteranceId?.let { utteranceCallbacks.remove(it)?.invoke() }
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            scope.launch {
                                _isSpeaking.value = false
                                utteranceId?.let { utteranceCallbacks.remove(it)?.invoke() }
                            }
                        }
                    })
                }
                fallbackReady = true
            }
        }
    }

    fun speakArabic(text: String, onComplete: (() -> Unit)? = null) {
        if (!soundEnabled || text.isBlank()) {
            onComplete?.invoke()
            return
        }
        val cleanText = text.trim()
        val persona = selectedPersona
        playWithEdgeTts(
            cacheKeyText = "ar|$cleanText",
            speakText = cleanText,
            voiceName = persona.voiceId,
            langCode = persona.langCode,
            fallbackLocale = if (persona == ShakerVoicePersona.HAMED) Locale("ar", "SA") else Locale("ar", "EG"),
            reportErrorToUi = false,
            onComplete = onComplete
        )
    }

    fun speakEnglish(text: String, onComplete: (() -> Unit)? = null) {
        if (!soundEnabled || text.isBlank()) {
            onComplete?.invoke()
            return
        }
        val cleanText = text.trim()
        val persona = selectedPersona
        playWithEdgeTts(
            cacheKeyText = "en|$cleanText",
            speakText = cleanText,
            voiceName = persona.englishVoiceId,
            langCode = "en-US",
            fallbackLocale = Locale.US,
            reportErrorToUi = false,
            onComplete = onComplete
        )
    }

    fun speakBilingual(arabicText: String, englishText: String) {
        if (!soundEnabled) return
        val ar = arabicText.trim()
        val en = englishText.trim()
        speakArabic(ar) {
            scope.launch {
                delay(220L)
                speakEnglish(en)
            }
        }
    }

    fun previewShakerVoice(childName: String) {
        edgeClient.clearDirectCooldown()
        val persona = selectedPersona
        val greeting = when (persona) {
            ShakerVoicePersona.SHAKIR ->
                "أهلاً يا $childName! أنا شاكر، رفيقك الدافئ في تطبيق هيا يا صغيري. هيا نتعلم العربية والإنجليزية معاً بصوت واضح وممتع."
            ShakerVoicePersona.HAMED ->
                "أهلاً يا $childName. أنا حامد، أرحب بك بهدوء ووقار في تطبيق هيا يا صغيري. هيا نبدأ رحلة التعلم الجميلة معاً."
        }
        playWithEdgeTts(
            cacheKeyText = "ar|$greeting",
            speakText = greeting,
            voiceName = persona.voiceId,
            langCode = persona.langCode,
            fallbackLocale = if (persona == ShakerVoicePersona.HAMED) Locale("ar", "SA") else Locale("ar", "EG"),
            reportErrorToUi = true,
            onComplete = null
        )
    }

    fun refreshOfflinePackStatus(clips: List<VoicePackClip>) {
        if (_offlinePackState.value.isDownloading) return
        val persona = selectedPersona
        var count = 0
        var totalBytes = 0L
        clips.forEach { clip ->
            val file = fileFor(persona.voiceId, clip.cacheKeyText)
            if (file.exists() && file.length() > 128L) {
                count++
                totalBytes += file.length()
            }
        }
        _offlinePackState.value = _offlinePackState.value.copy(
            downloadedCount = count,
            totalCount = clips.size,
            sizeBytes = totalBytes,
            currentLabel = if (count >= clips.size && clips.isNotEmpty()) {
                "جميع مقاطع MP3 جاهزة بدون نت!"
            } else {
                ""
            },
            errorMessage = null,
            completedMessage = if (count >= clips.size && clips.isNotEmpty()) {
                "حزمة ${persona.titleAr} محمّلة بالكامل (${clips.size} ملف MP3)!"
            } else {
                null
            }
        )
    }

    /**
     * Downloads all missing MP3 clips using Microsoft Edge TTS into persistent local storage (`filesDir`).
     * Zero daily 10-request quota — resumes seamlessly from where it stopped.
     */
    fun downloadOfflinePack(clips: List<VoicePackClip>) {
        if (downloadPackJob?.isActive == true || clips.isEmpty()) return
        edgeClient.clearDirectCooldown()
        val persona = selectedPersona
        val proxyUrl = edgeProxyUrl

        downloadPackJob = scope.launch {
            var alreadyDone = 0
            var totalBytes = 0L
            val missing = mutableListOf<VoicePackClip>()

            clips.forEach { clip ->
                val f = fileFor(persona.voiceId, clip.cacheKeyText)
                if (f.exists() && f.length() > 128L) {
                    alreadyDone++
                    totalBytes += f.length()
                } else {
                    missing.add(clip)
                }
            }

            if (missing.isEmpty()) {
                _offlinePackState.value = OfflinePackState(
                    isDownloading = false,
                    downloadedCount = clips.size,
                    totalCount = clips.size,
                    sizeBytes = totalBytes,
                    completedMessage = "حزمة ${persona.titleAr} جاهزة بالكامل بدون إنترنت! 🎉"
                )
                return@launch
            }

            _offlinePackState.value = OfflinePackState(
                isDownloading = true,
                downloadedCount = alreadyDone,
                totalCount = clips.size,
                sizeBytes = totalBytes,
                currentLabel = "جاري تجهيز الاتصال بـ Edge TTS..."
            )

            var done = alreadyDone
            var failed = 0
            var lastErr: String? = null

            for (clip in missing) {
                _offlinePackState.value = _offlinePackState.value.copy(
                    currentLabel = clip.labelAr,
                    downloadedCount = done,
                    sizeBytes = totalBytes
                )
                try {
                    val voiceId = if (clip.isEnglish) persona.englishVoiceId else persona.voiceId
                    val lang = if (clip.isEnglish) "en-US" else persona.langCode
                    val size = synthesizeAndSaveMp3(
                        personaStorageId = persona.voiceId,
                        cacheKeyText = clip.cacheKeyText,
                        text = clip.textToSpeak,
                        voiceName = voiceId,
                        langCode = lang,
                        proxyUrl = proxyUrl
                    )
                    done++
                    totalBytes += size
                    failed = 0
                } catch (e: CancellationException) {
                    _offlinePackState.value = _offlinePackState.value.copy(
                        isDownloading = false,
                        downloadedCount = done,
                        sizeBytes = totalBytes,
                        currentLabel = "تم الإيقاف مؤقتاً — يمكنك الإكمال لاحقاً"
                    )
                    throw e
                } catch (e: EdgeTtsForbiddenException) {
                    // Fail fast on HTTP 403 instead of retrying and spamming logs
                    Log.w(TAG, "Offline pack stopped on HTTP 403: ${e.message}")
                    _offlinePackState.value = OfflinePackState(
                        isDownloading = false,
                        downloadedCount = done,
                        totalCount = clips.size,
                        sizeBytes = totalBytes,
                        errorMessage = e.message
                    )
                    return@launch
                } catch (e: Exception) {
                    failed++
                    lastErr = e.localizedMessage ?: "تعذّر تحميل المقطع"
                    Log.w(TAG, "Edge MP3 clip failed (${clip.labelAr}): ${e.message}")
                    if (failed >= 4) {
                        _offlinePackState.value = OfflinePackState(
                            isDownloading = false,
                            downloadedCount = done,
                            totalCount = clips.size,
                            sizeBytes = totalBytes,
                            errorMessage = "توقّف التحميل عند $done / ${clips.size}. $lastErr"
                        )
                        return@launch
                    }
                }
                delay(120L)
            }

            _offlinePackState.value = OfflinePackState(
                isDownloading = false,
                downloadedCount = done,
                totalCount = clips.size,
                sizeBytes = totalBytes,
                errorMessage = if (done < clips.size) "تم حفظ $done من ${clips.size} مقطع. اضغط إكمال لمحاولة البقية." else null,
                completedMessage = if (done >= clips.size) "اكتمل تحميل حزمة MP3 (${persona.titleAr}) بدون إنترنت! 🎉" else null
            )
        }
    }

    fun cancelOfflineDownload() {
        downloadPackJob?.cancel()
        downloadPackJob = null
    }

    fun deleteOfflinePack(clips: List<VoicePackClip>) {
        cancelOfflineDownload()
        val personaPrefix = "${selectedPersona.voiceId}_"
        try {
            packDir.listFiles()?.forEach { f ->
                if (f.name.startsWith(personaPrefix)) {
                    f.delete()
                }
            }
        } catch (_: Exception) { }
        _offlinePackState.value = OfflinePackState(
            isDownloading = false,
            downloadedCount = 0,
            totalCount = clips.size,
            sizeBytes = 0L,
            currentLabel = "تم حذف ملفات MP3 المحفوظة."
        )
    }

    private fun playWithEdgeTts(
        cacheKeyText: String,
        speakText: String,
        voiceName: String,
        langCode: String,
        fallbackLocale: Locale,
        reportErrorToUi: Boolean,
        onComplete: (() -> Unit)?
    ) {
        stopSpeaking()
        if (reportErrorToUi) {
            _lastError.value = null
        }

        val persona = selectedPersona
        val proxyUrl = edgeProxyUrl
        val mp3File = fileFor(persona.voiceId, cacheKeyText)

        activeSpeakJob = scope.launch {
            try {
                if (!mp3File.exists() || mp3File.length() <= 128L) {
                    _isGenerating.value = true
                    synthesizeAndSaveMp3(
                        personaStorageId = persona.voiceId,
                        cacheKeyText = cacheKeyText,
                        text = speakText,
                        voiceName = voiceName,
                        langCode = langCode,
                        proxyUrl = proxyUrl
                    )
                    _isGenerating.value = false
                }
                _lastError.value = null
                playAudioFile(mp3File, onComplete)
            } catch (e: TimeoutCancellationException) {
                _isGenerating.value = false
                Log.w(TAG, "Edge TTS timed out; using on-device voice fallback.")
                if (reportErrorToUi) {
                    _lastError.value = "انتهى وقت الاتصال بخادم Edge TTS."
                }
                speakNaturalOfflineFallback(speakText, fallbackLocale, onComplete)
            } catch (e: CancellationException) {
                _isGenerating.value = false
                throw e
            } catch (e: EdgeTtsForbiddenException) {
                _isGenerating.value = false
                Log.w(TAG, "Edge TTS HTTP 403 fallback active.")
                if (reportErrorToUi) {
                    _lastError.value = e.message
                }
                speakNaturalOfflineFallback(speakText, fallbackLocale, onComplete)
            } catch (e: Exception) {
                _isGenerating.value = false
                Log.w(TAG, "Edge TTS unavailable (${e.message}); using on-device voice fallback.")
                if (reportErrorToUi) {
                    _lastError.value = e.localizedMessage ?: "تعذّر توليد الصوت عبر Edge TTS."
                }
                speakNaturalOfflineFallback(speakText, fallbackLocale, onComplete)
            }
        }
    }

    private suspend fun synthesizeAndSaveMp3(
        personaStorageId: String,
        cacheKeyText: String,
        text: String,
        voiceName: String,
        langCode: String,
        proxyUrl: String
    ): Long = withTimeout(SYNTH_TIMEOUT_MS) {
        withContext(Dispatchers.IO) {
            val file = fileFor(personaStorageId, cacheKeyText)
            val mp3Bytes = edgeClient.synthesizeMp3(
                text = text,
                voiceName = voiceName,
                langCode = langCode,
                ratePercent = if (personaStorageId == ShakerVoicePersona.HAMED.voiceId) "-6%" else "-2%",
                pitchOffset = "+0Hz",
                customProxyBaseUrl = proxyUrl
            )
            file.writeBytes(mp3Bytes)
            mp3Bytes.size.toLong()
        }
    }

    private fun fileFor(personaStorageId: String, cacheKeyText: String): File {
        val hash = hashKey("$personaStorageId|$cacheKeyText")
        return File(packDir, "${personaStorageId}_${hash}.mp3")
    }

    private fun playAudioFile(file: File, onComplete: (() -> Unit)?) {
        releaseMediaPlayer()
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnPreparedListener { mp ->
                    _isSpeaking.value = true
                    mp.start()
                }
                setOnCompletionListener {
                    _isSpeaking.value = false
                    releaseMediaPlayer()
                    onComplete?.invoke()
                }
                setOnErrorListener { _, what, extra ->
                    Log.w(TAG, "MediaPlayer error what=$what extra=$extra")
                    _isSpeaking.value = false
                    releaseMediaPlayer()
                    onComplete?.invoke()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            Log.w(TAG, "Failed to play MP3 file: ${e.message}")
            _isSpeaking.value = false
            releaseMediaPlayer()
            onComplete?.invoke()
        }
    }

    private fun speakNaturalOfflineFallback(text: String, locale: Locale, onComplete: (() -> Unit)?) {
        val engine = fallbackTts
        if (!fallbackReady || engine == null) {
            onComplete?.invoke()
            return
        }
        try {
            val bestVoice = pickBestDeviceVoice(engine, locale)
            if (bestVoice != null) {
                engine.voice = bestVoice
            } else if (engine.isLanguageAvailable(locale) >= TextToSpeech.LANG_AVAILABLE) {
                engine.language = locale
            } else if (engine.isLanguageAvailable(Locale(locale.language)) >= TextToSpeech.LANG_AVAILABLE) {
                engine.language = Locale(locale.language)
            }
            engine.setPitch(1.0f)
            engine.setSpeechRate(
                if (selectedPersona == ShakerVoicePersona.HAMED && locale.language == "ar") 0.94f else 0.98f
            )
            val utteranceId = "fb_${System.nanoTime()}"
            if (onComplete != null) {
                utteranceCallbacks[utteranceId] = onComplete
            }
            val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            if (result != TextToSpeech.SUCCESS) {
                utteranceCallbacks.remove(utteranceId)?.invoke()
            }
        } catch (_: Exception) {
            onComplete?.invoke()
        }
    }

    private fun pickBestDeviceVoice(engine: TextToSpeech, targetLocale: Locale): Voice? {
        return try {
            val voices = engine.voices?.filter {
                it.locale.language.equals(targetLocale.language, ignoreCase = true)
            }.orEmpty()
            voices.maxByOrNull { v ->
                var score = 0
                if (v.locale.country.equals(targetLocale.country, ignoreCase = true)) score += 30
                score += v.quality / 10
                val n = v.name.lowercase(Locale.US)
                if (n.contains("male") || n.contains("shakir") || n.contains("hamed") || n.contains("maged")) score += 20
                if (n.contains("neural") || n.contains("enhanced") || n.contains("wavenet")) score += 25
                if (v.isNetworkConnectionRequired) score -= 5 // prefer reliable offline voices
                score
            }
        } catch (_: Exception) {
            null
        }
    }

    fun clearError() {
        _lastError.value = null
    }

    fun stopSpeaking() {
        activeSpeakJob?.cancel()
        activeSpeakJob = null
        utteranceCallbacks.clear()
        _isGenerating.value = false
        _isSpeaking.value = false
        releaseMediaPlayer()
        try {
            fallbackTts?.stop()
        } catch (_: Exception) { }
    }

    private fun releaseMediaPlayer() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) { }
        try {
            mediaPlayer?.reset()
            mediaPlayer?.release()
        } catch (_: Exception) { }
        mediaPlayer = null
    }

    fun playPop() {
        if (!soundEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
        } catch (_: Exception) { }
    }

    fun playSuccess() {
        if (!soundEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 150)
        } catch (_: Exception) { }
    }

    fun playTryAgain() {
        if (!soundEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 120)
        } catch (_: Exception) { }
    }

    fun playCelebration() {
        if (!soundEnabled) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 220)
        } catch (_: Exception) { }
    }

    fun release() {
        cancelOfflineDownload()
        stopSpeaking()
        scope.cancel()
        try {
            fallbackTts?.shutdown()
            toneGenerator?.release()
        } catch (_: Exception) { }
    }

    private fun hashKey(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }.take(28)
    }
}
