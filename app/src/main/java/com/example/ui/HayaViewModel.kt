package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.KidsAudioManager
import com.example.data.ProgressRepository
import com.example.data.catalog.StoriesAndRewardsCatalog
import com.example.data.local.DailyActivityEntity
import com.example.data.local.GameScoreEntity
import com.example.data.local.HayaDatabase
import com.example.data.local.KidsPreferences
import com.example.data.local.LearnedItemEntity
import com.example.data.local.StoryProgressEntity
import com.example.data.local.UnlockedStickerEntity
import com.example.data.local.UserSettings
import com.example.data.model.ChildLevel
import com.example.data.model.LevelHelper
import com.example.data.model.ProgressSnapshot
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class WeeklyDayStat(
    val dateKey: String,
    val dayShortAr: String,
    val starsEarned: Int,
    val itemsLearned: Int,
    val storiesRead: Int,
    val gamesPlayed: Int,
    val correctAnswers: Int,
    val totalAnswers: Int
)

data class CelebrationOverlayState(
    val visible: Boolean = false,
    val message: String = "",
    val starsAdded: Int = 0
)

data class HayaUiState(
    val settings: UserSettings = UserSettings(),
    val level: ChildLevel = LevelHelper.forStars(0),
    val learnedItems: List<LearnedItemEntity> = emptyList(),
    val learnedIds: Set<String> = emptySet(),
    val storyProgressMap: Map<String, StoryProgressEntity> = emptyMap(),
    val gameScoreMap: Map<String, GameScoreEntity> = emptyMap(),
    val unlockedStickerIds: Set<String> = emptySet(),
    val weeklyStats: List<WeeklyDayStat> = emptyList(),
    val weeklyTotalStars: Int = 0,
    val weeklyTotalItems: Int = 0,
    val weeklyTotalStories: Int = 0,
    val weeklyTotalGames: Int = 0,
    val weeklyActiveDays: Int = 0,
    val accuracyPercent: Int = 0,
    val snapshot: ProgressSnapshot = ProgressSnapshot(0, 1, 0, 0, 0, 0, 0, 0, 0)
)

class HayaViewModel(application: Application) : AndroidViewModel(application) {

    private val database = HayaDatabase.getInstance(application)
    private val preferences = KidsPreferences(application)
    private val repository = ProgressRepository(database.progressDao(), preferences)
    val audio = KidsAudioManager(application)

    // Always play animated welcome entrance on every fresh app launch!
    private val _showWelcomeEntrance = MutableStateFlow(true)
    val showWelcomeEntrance: StateFlow<Boolean> = _showWelcomeEntrance.asStateFlow()

    private val _celebration = MutableStateFlow(CelebrationOverlayState())
    val celebration: StateFlow<CelebrationOverlayState> = _celebration.asStateFlow()

    val uiState: StateFlow<HayaUiState> = combine(
        repository.settings,
        repository.learnedItems,
        repository.storyProgress,
        repository.gameScores,
        repository.recentDailyActivity,
        repository.unlockedStickers
    ) { values ->
        val settings = values[0] as UserSettings
        @Suppress("UNCHECKED_CAST")
        val learned = values[1] as List<LearnedItemEntity>
        @Suppress("UNCHECKED_CAST")
        val stories = values[2] as List<StoryProgressEntity>
        @Suppress("UNCHECKED_CAST")
        val games = values[3] as List<GameScoreEntity>
        @Suppress("UNCHECKED_CAST")
        val dailies = values[4] as List<DailyActivityEntity>
        @Suppress("UNCHECKED_CAST")
        val stickers = values[5] as List<UnlockedStickerEntity>

        // Keep audio manager synced with Microsoft Edge Neural TTS preferences
        audio.soundEnabled = settings.soundEnabled
        audio.selectedPersona = com.example.audio.ShakerVoicePersona.entries
            .find { it.voiceId == settings.shakerVoiceId } ?: com.example.audio.ShakerVoicePersona.SHAKIR
        audio.edgeProxyUrl = settings.edgeProxyUrl

        val dailyMap = dailies.associateBy { it.dateKey }
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val weekly = repository.last7DateKeys().map { key ->
            val entity = dailyMap[key]
            val cal = Calendar.getInstance()
            try {
                parser.parse(key)?.let { cal.time = it }
            } catch (_: Exception) { }
            val dayLabel = arabicDayShort(cal.get(Calendar.DAY_OF_WEEK))
            WeeklyDayStat(
                dateKey = key,
                dayShortAr = dayLabel,
                starsEarned = entity?.starsEarned ?: 0,
                itemsLearned = entity?.itemsLearned ?: 0,
                storiesRead = entity?.storiesRead ?: 0,
                gamesPlayed = entity?.gamesPlayed ?: 0,
                correctAnswers = entity?.correctAnswers ?: 0,
                totalAnswers = entity?.totalAnswers ?: 0
            )
        }

        val arCount = learned.count { it.itemType == "arabic_letter" }
        val enCount = learned.count { it.itemType == "english_letter" }
        val numCount = learned.count { it.itemType == "number" }
        val wordCount = learned.count { it.itemType == "word" }
        val completedStories = stories.count { it.completed }
        val totalGamesPlayed = games.sumOf { it.timesPlayed }
        val totalCorrect = games.sumOf { it.correctAnswers }
        val totalAnswers = games.sumOf { it.totalAnswers }
        val accuracy = if (totalAnswers > 0) ((totalCorrect * 100f) / totalAnswers).toInt() else 0

        val snapshot = ProgressSnapshot(
            totalEarnedStars = settings.totalEarnedStars,
            streakDays = settings.streakDays,
            learnedArabicLetters = arCount,
            learnedEnglishLetters = enCount,
            learnedNumbers = numCount,
            learnedWords = wordCount,
            completedStories = completedStories,
            totalGamesPlayed = totalGamesPlayed,
            unlockedStickers = stickers.size
        )

        HayaUiState(
            settings = settings,
            level = LevelHelper.forStars(settings.totalEarnedStars),
            learnedItems = learned,
            learnedIds = learned.map { it.itemId }.toSet(),
            storyProgressMap = stories.associateBy { it.storyId },
            gameScoreMap = games.associateBy { it.gameId },
            unlockedStickerIds = stickers.map { it.stickerId }.toSet(),
            weeklyStats = weekly,
            weeklyTotalStars = weekly.sumOf { it.starsEarned },
            weeklyTotalItems = weekly.sumOf { it.itemsLearned },
            weeklyTotalStories = weekly.sumOf { it.storiesRead },
            weeklyTotalGames = weekly.sumOf { it.gamesPlayed },
            weeklyActiveDays = weekly.count {
                it.starsEarned > 0 || it.itemsLearned > 0 || it.storiesRead > 0 || it.gamesPlayed > 0
            },
            accuracyPercent = accuracy,
            snapshot = snapshot
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HayaUiState()
    )

    fun dismissWelcomeEntrance() {
        audio.playPop()
        _showWelcomeEntrance.value = false
    }

    fun replayWelcomeEntrance() {
        audio.playPop()
        _showWelcomeEntrance.value = true
    }

    fun markCardLearned(
        itemId: String,
        categoryId: String,
        labelAr: String,
        labelEn: String,
        itemType: String
    ) {
        viewModelScope.launch {
            val isNew = repository.markItemLearned(itemId, categoryId, labelAr, labelEn, itemType)
            if (isNew) {
                audio.playSuccess()
                triggerCelebration("أحسنت يا بطل! تعلّمت \"$labelAr\"", 5)
            } else {
                audio.playPop()
            }
        }
    }

    fun saveStoryPage(storyId: String, pageIndex: Int) {
        viewModelScope.launch {
            repository.updateStoryPage(storyId, pageIndex)
        }
    }

    fun completeStory(storyId: String, storyTitleAr: String) {
        viewModelScope.launch {
            val stars = repository.completeStory(storyId)
            audio.playCelebration()
            audio.speakArabic("مبروك يا بطل! أنهيت قصة $storyTitleAr")
            triggerCelebration("أتممت قصة \"$storyTitleAr\"!", stars)
        }
    }

    fun finishGame(
        gameId: String,
        gameTitleAr: String,
        score: Int,
        correct: Int,
        total: Int,
        starsEarned: Int
    ) {
        viewModelScope.launch {
            repository.recordGameResult(gameId, score, correct, total, starsEarned)
            if (starsEarned > 0) {
                audio.playCelebration()
                triggerCelebration("رائع في $gameTitleAr!", starsEarned)
            }
        }
    }

    fun buySticker(stickerId: String, cost: Int, nameAr: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.buySticker(stickerId, cost)
            if (success) {
                audio.playCelebration()
                triggerCelebration("حصلت على ملصق $nameAr!", 0)
            } else {
                audio.playTryAgain()
            }
            onResult(success)
        }
    }

    fun updateChildName(name: String) {
        viewModelScope.launch {
            repository.setChildName(name)
            audio.playSuccess()
        }
    }

    fun toggleSound(enabled: Boolean) {
        audio.soundEnabled = enabled
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setSpeechRate(rate: Float) {
        viewModelScope.launch { repository.setSpeechRate(rate) }
    }

    fun setSpeechPitch(pitch: Float) {
        viewModelScope.launch { repository.setSpeechPitch(pitch) }
    }

    fun updateEdgeProxyUrl(url: String) {
        audio.edgeProxyUrl = url.trim()
        viewModelScope.launch { repository.setEdgeProxyUrl(url) }
    }

    fun selectShakerPersona(persona: com.example.audio.ShakerVoicePersona) {
        audio.selectedPersona = persona
        viewModelScope.launch { repository.setShakerVoiceId(persona.voiceId) }
        audio.refreshOfflinePackStatus(buildOfflineVoicePackClips())
        audio.previewShakerVoice(uiState.value.settings.childName)
    }

    fun previewShakerVoice() {
        audio.previewShakerVoice(uiState.value.settings.childName)
    }

    fun buildOfflineVoicePackClips(): List<com.example.audio.VoicePackClip> {
        val clips = LinkedHashMap<String, com.example.audio.VoicePackClip>()
        val childName = uiState.value.settings.childName

        val welcomeAr = when (audio.selectedPersona) {
            com.example.audio.ShakerVoicePersona.SHAKIR ->
                "مرحباً يا $childName. أنا شاكر، أهلاً بك في تطبيق هيا يا صغيري. هيا نتعلم معاً بهدوء ومرح."
            com.example.audio.ShakerVoicePersona.HAMED ->
                "مرحباً يا $childName. أنا حامد، أهلاً بك في تطبيق هيا يا صغيري. هيا نتعلم معاً بهدوء ومرح."
        }
        clips["ar|$welcomeAr"] = com.example.audio.VoicePackClip(
            cacheKeyText = "ar|$welcomeAr",
            textToSpeak = welcomeAr,
            isEnglish = false,
            labelAr = "رسالة الترحيب"
        )

        com.example.data.catalog.WordsAndNumbersCatalog.allCategories.forEach { cat ->
            cat.items.forEach { item ->
                val ar = item.speakAr.trim()
                if (ar.isNotEmpty()) {
                    clips["ar|$ar"] = com.example.audio.VoicePackClip(
                        cacheKeyText = "ar|$ar",
                        textToSpeak = ar,
                        isEnglish = false,
                        labelAr = "${cat.titleAr}: ${item.titleAr}"
                    )
                }
                val en = item.speakEn.trim()
                if (en.isNotEmpty()) {
                    clips["en|$en"] = com.example.audio.VoicePackClip(
                        cacheKeyText = "en|$en",
                        textToSpeak = en,
                        isEnglish = true,
                        labelAr = "${cat.titleEn}: ${item.titleEn}"
                    )
                }
            }
        }

        StoriesAndRewardsCatalog.stories.forEach { story ->
            story.pages.forEachIndexed { idx, page ->
                val ar = page.textAr.trim()
                if (ar.isNotEmpty()) {
                    clips["ar|$ar"] = com.example.audio.VoicePackClip(
                        cacheKeyText = "ar|$ar",
                        textToSpeak = ar,
                        isEnglish = false,
                        labelAr = "قصة ${story.titleAr} (صفحة ${idx + 1})"
                    )
                }
                val en = page.textEn.trim()
                if (en.isNotEmpty()) {
                    clips["en|$en"] = com.example.audio.VoicePackClip(
                        cacheKeyText = "en|$en",
                        textToSpeak = en,
                        isEnglish = true,
                        labelAr = "Story ${story.titleEn} (p.${idx + 1})"
                    )
                }
            }
        }

        return clips.values.toList()
    }

    fun refreshOfflineVoicePackStatus() {
        audio.refreshOfflinePackStatus(buildOfflineVoicePackClips())
    }

    fun downloadOfflineVoicePack() {
        audio.downloadOfflinePack(buildOfflineVoicePackClips())
    }

    fun cancelOfflineVoicePackDownload() {
        audio.cancelOfflineDownload()
    }

    fun deleteOfflineVoicePack() {
        audio.deleteOfflinePack(buildOfflineVoicePackClips())
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkMode(enabled) }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
            audio.playPop()
        }
    }

    fun buildParentSummaryText(): String {
        val s = uiState.value
        val unlockedBadges = StoriesAndRewardsCatalog.badges.count {
            it.progressProvider(s.snapshot) >= it.target
        }
        return buildString {
            appendLine("📊 تقرير تقدم الطفل — تطبيق هيا يا صغيري")
            appendLine("الاسم: ${s.settings.childName}")
            appendLine("المستوى: ${s.level.titleAr} (المستوى ${s.level.level})")
            appendLine("إجمالي النجوم المكتسبة: ${s.settings.totalEarnedStars} ⭐")
            appendLine("أيام الاستمرار المتتالية: ${s.settings.streakDays} يوم")
            appendLine("الحروف العربية المتعلمة: ${s.snapshot.learnedArabicLetters} / 28")
            appendLine("الحروف الإنجليزية المتعلمة: ${s.snapshot.learnedEnglishLetters} / 26")
            appendLine("الأرقام المتعلمة: ${s.snapshot.learnedNumbers} / 12")
            appendLine("الكلمات المتعلمة: ${s.snapshot.learnedWords}")
            appendLine("القصص المكتملة: ${s.snapshot.completedStories} / ${StoriesAndRewardsCatalog.stories.size}")
            appendLine("الألعاب المكتملة: ${s.snapshot.totalGamesPlayed}")
            appendLine("دقة الإجابات: ${s.accuracyPercent}%")
            appendLine("شارات الإنجاز المفتوحة: $unlockedBadges / ${StoriesAndRewardsCatalog.badges.size}")
            appendLine("نجوم هذا الأسبوع: ${s.weeklyTotalStars} ⭐ في ${s.weeklyActiveDays} أيام نشطة")
        }
    }

    private fun triggerCelebration(message: String, stars: Int) {
        viewModelScope.launch {
            _celebration.value = CelebrationOverlayState(
                visible = true,
                message = message,
                starsAdded = stars
            )
            delay(2300)
            _celebration.value = CelebrationOverlayState(visible = false)
        }
    }

    private fun arabicDayShort(dayOfWeek: Int): String = when (dayOfWeek) {
        Calendar.SATURDAY -> "سبت"
        Calendar.SUNDAY -> "أحد"
        Calendar.MONDAY -> "إثنين"
        Calendar.TUESDAY -> "ثلاثاء"
        Calendar.WEDNESDAY -> "أربعاء"
        Calendar.THURSDAY -> "خميس"
        Calendar.FRIDAY -> "جمعة"
        else -> ""
    }

    override fun onCleared() {
        audio.release()
        super.onCleared()
    }
}
