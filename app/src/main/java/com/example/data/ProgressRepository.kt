package com.example.data

import com.example.data.local.DailyActivityEntity
import com.example.data.local.GameScoreEntity
import com.example.data.local.KidsPreferences
import com.example.data.local.LearnedItemEntity
import com.example.data.local.ProgressDao
import com.example.data.local.StoryProgressEntity
import com.example.data.local.UnlockedStickerEntity
import com.example.data.local.UserSettings
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ProgressRepository(
    private val dao: ProgressDao,
    private val preferences: KidsPreferences
) {
    val settings: Flow<UserSettings> = preferences.settings
    val learnedItems: Flow<List<LearnedItemEntity>> = dao.observeLearnedItems()
    val storyProgress: Flow<List<StoryProgressEntity>> = dao.observeStoryProgress()
    val gameScores: Flow<List<GameScoreEntity>> = dao.observeGameScores()
    val recentDailyActivity: Flow<List<DailyActivityEntity>> = dao.observeRecentDailyActivity()
    val unlockedStickers: Flow<List<UnlockedStickerEntity>> = dao.observeUnlockedStickers()

    fun todayKey(): String = formatDateKey(Calendar.getInstance())

    fun yesterdayKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return formatDateKey(cal)
    }

    fun last7DateKeys(): List<String> {
        val keys = mutableListOf<String>()
        for (i in 6 downTo 0) {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -i)
            keys.add(formatDateKey(cal))
        }
        return keys
    }

    private fun formatDateKey(cal: Calendar): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    suspend fun markItemLearned(
        itemId: String,
        categoryId: String,
        labelAr: String,
        labelEn: String,
        itemType: String
    ): Boolean {
        val alreadyExists = dao.countLearnedItem(itemId) > 0
        if (alreadyExists) return false

        dao.upsertLearnedItem(
            LearnedItemEntity(
                itemId = itemId,
                categoryId = categoryId,
                labelAr = labelAr,
                labelEn = labelEn,
                itemType = itemType
            )
        )
        val stars = 5
        val today = todayKey()
        preferences.addStars(stars, today, yesterdayKey())
        val existing = dao.getDailyActivity(today) ?: DailyActivityEntity(dateKey = today)
        dao.upsertDailyActivity(
            existing.copy(
                starsEarned = existing.starsEarned + stars,
                itemsLearned = existing.itemsLearned + 1
            )
        )
        return true
    }

    suspend fun updateStoryPage(storyId: String, pageIndex: Int) {
        val existing = dao.getStoryProgress(storyId)
        dao.upsertStoryProgress(
            StoryProgressEntity(
                storyId = storyId,
                completed = existing?.completed ?: false,
                lastPageIndex = pageIndex,
                completedCount = existing?.completedCount ?: 0,
                lastReadAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun completeStory(storyId: String): Int {
        val existing = dao.getStoryProgress(storyId)
        val firstTime = existing?.completed != true
        val rewardStars = if (firstTime) 25 else 10
        dao.upsertStoryProgress(
            StoryProgressEntity(
                storyId = storyId,
                completed = true,
                lastPageIndex = 0,
                completedCount = (existing?.completedCount ?: 0) + 1,
                lastReadAt = System.currentTimeMillis()
            )
        )
        val today = todayKey()
        preferences.addStars(rewardStars, today, yesterdayKey())
        val activity = dao.getDailyActivity(today) ?: DailyActivityEntity(dateKey = today)
        dao.upsertDailyActivity(
            activity.copy(
                starsEarned = activity.starsEarned + rewardStars,
                storiesRead = activity.storiesRead + 1
            )
        )
        return rewardStars
    }

    suspend fun recordGameResult(
        gameId: String,
        score: Int,
        correctAnswers: Int,
        totalAnswers: Int,
        starsEarned: Int
    ) {
        val existing = dao.getGameScore(gameId)
        dao.upsertGameScore(
            GameScoreEntity(
                gameId = gameId,
                bestScore = maxOf(existing?.bestScore ?: 0, score),
                timesPlayed = (existing?.timesPlayed ?: 0) + 1,
                totalStarsEarned = (existing?.totalStarsEarned ?: 0) + starsEarned,
                correctAnswers = (existing?.correctAnswers ?: 0) + correctAnswers,
                totalAnswers = (existing?.totalAnswers ?: 0) + totalAnswers,
                lastPlayedAt = System.currentTimeMillis()
            )
        )
        val today = todayKey()
        if (starsEarned > 0) {
            preferences.addStars(starsEarned, today, yesterdayKey())
        }
        val activity = dao.getDailyActivity(today) ?: DailyActivityEntity(dateKey = today)
        dao.upsertDailyActivity(
            activity.copy(
                starsEarned = activity.starsEarned + starsEarned,
                gamesPlayed = activity.gamesPlayed + 1,
                correctAnswers = activity.correctAnswers + correctAnswers,
                totalAnswers = activity.totalAnswers + totalAnswers
            )
        )
    }

    suspend fun buySticker(stickerId: String, cost: Int): Boolean {
        val ok = preferences.spendStars(cost)
        if (ok) {
            dao.insertSticker(UnlockedStickerEntity(stickerId = stickerId))
        }
        return ok
    }

    suspend fun setChildName(name: String) = preferences.setChildName(name)
    suspend fun setSoundEnabled(enabled: Boolean) = preferences.setSoundEnabled(enabled)
    suspend fun setShakerVoiceId(voiceId: String) = preferences.setShakerVoiceId(voiceId)
    suspend fun setEdgeProxyUrl(url: String) = preferences.setEdgeProxyUrl(url)
    suspend fun setSpeechRate(rate: Float) = preferences.setSpeechRate(rate)
    suspend fun setSpeechPitch(pitch: Float) = preferences.setSpeechPitch(pitch)
    suspend fun setDarkMode(enabled: Boolean) = preferences.setDarkMode(enabled)

    suspend fun resetAllProgress() {
        dao.clearLearnedItems()
        dao.clearStoryProgress()
        dao.clearGameScores()
        dao.clearDailyActivity()
        dao.clearUnlockedStickers()
        preferences.resetStats()
    }
}
