package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "haya_prefs")

data class UserSettings(
    val childName: String = "صغيري البطل",
    val totalEarnedStars: Int = 0,
    val spentStars: Int = 0,
    val streakDays: Int = 1,
    val lastActiveDate: String = "",
    val soundEnabled: Boolean = true,
    val shakerVoiceId: String = "ar-EG-ShakirNeural",
    val edgeProxyUrl: String = "",
    val speechRate: Float = 1.0f,
    val speechPitch: Float = 1.0f,
    val darkMode: Boolean = false
) {
    val availableStars: Int get() = (totalEarnedStars - spentStars).coerceAtLeast(0)
}

class KidsPreferences(private val context: Context) {
    private object Keys {
        val CHILD_NAME = stringPreferencesKey("child_name")
        val TOTAL_EARNED_STARS = intPreferencesKey("total_earned_stars")
        val SPENT_STARS = intPreferencesKey("spent_stars")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SHAKER_VOICE_ID = stringPreferencesKey("shaker_voice_id")
        val EDGE_PROXY_URL = stringPreferencesKey("edge_proxy_url")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val SPEECH_PITCH = floatPreferencesKey("speech_pitch")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            childName = prefs[Keys.CHILD_NAME] ?: "صغيري البطل",
            totalEarnedStars = prefs[Keys.TOTAL_EARNED_STARS] ?: 0,
            spentStars = prefs[Keys.SPENT_STARS] ?: 0,
            streakDays = prefs[Keys.STREAK_DAYS] ?: 1,
            lastActiveDate = prefs[Keys.LAST_ACTIVE_DATE] ?: "",
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            shakerVoiceId = prefs[Keys.SHAKER_VOICE_ID] ?: "ar-EG-ShakirNeural",
            edgeProxyUrl = prefs[Keys.EDGE_PROXY_URL] ?: "",
            speechRate = prefs[Keys.SPEECH_RATE] ?: 1.0f,
            speechPitch = prefs[Keys.SPEECH_PITCH] ?: 1.0f,
            darkMode = prefs[Keys.DARK_MODE] ?: false
        )
    }

    suspend fun setChildName(name: String) {
        val cleaned = name.trim().ifEmpty { "صغيري البطل" }
        context.dataStore.edit { it[Keys.CHILD_NAME] = cleaned }
    }

    suspend fun addStars(amount: Int, todayKey: String, yesterdayKey: String) {
        if (amount <= 0) return
        context.dataStore.edit { prefs ->
            val currentTotal = prefs[Keys.TOTAL_EARNED_STARS] ?: 0
            prefs[Keys.TOTAL_EARNED_STARS] = currentTotal + amount

            val last = prefs[Keys.LAST_ACTIVE_DATE] ?: ""
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            when (last) {
                todayKey -> if (currentStreak == 0) prefs[Keys.STREAK_DAYS] = 1
                yesterdayKey -> prefs[Keys.STREAK_DAYS] = currentStreak + 1
                else -> prefs[Keys.STREAK_DAYS] = 1
            }
            prefs[Keys.LAST_ACTIVE_DATE] = todayKey
        }
    }

    suspend fun spendStars(amount: Int): Boolean {
        var success = false
        context.dataStore.edit { prefs ->
            val total = prefs[Keys.TOTAL_EARNED_STARS] ?: 0
            val spent = prefs[Keys.SPENT_STARS] ?: 0
            if (total - spent >= amount) {
                prefs[Keys.SPENT_STARS] = spent + amount
                success = true
            }
        }
        return success
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setShakerVoiceId(voiceId: String) {
        context.dataStore.edit { it[Keys.SHAKER_VOICE_ID] = voiceId }
    }

    suspend fun setEdgeProxyUrl(url: String) {
        context.dataStore.edit { it[Keys.EDGE_PROXY_URL] = url.trim() }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.dataStore.edit { it[Keys.SPEECH_RATE] = rate.coerceIn(0.65f, 1.15f) }
    }

    suspend fun setSpeechPitch(pitch: Float) {
        context.dataStore.edit { it[Keys.SPEECH_PITCH] = pitch.coerceIn(0.65f, 1.0f) }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun resetStats() {
        context.dataStore.edit { prefs ->
            prefs[Keys.TOTAL_EARNED_STARS] = 0
            prefs[Keys.SPENT_STARS] = 0
            prefs[Keys.STREAK_DAYS] = 1
            prefs[Keys.LAST_ACTIVE_DATE] = ""
        }
    }
}
