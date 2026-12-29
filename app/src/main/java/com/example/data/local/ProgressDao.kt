package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {
    // Learned items
    @Query("SELECT * FROM learned_items ORDER BY learnedAt DESC")
    fun observeLearnedItems(): Flow<List<LearnedItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLearnedItem(item: LearnedItemEntity)

    @Query("SELECT COUNT(*) FROM learned_items WHERE itemId = :itemId")
    suspend fun countLearnedItem(itemId: String): Int

    // Story progress
    @Query("SELECT * FROM story_progress")
    fun observeStoryProgress(): Flow<List<StoryProgressEntity>>

    @Query("SELECT * FROM story_progress WHERE storyId = :storyId LIMIT 1")
    suspend fun getStoryProgress(storyId: String): StoryProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStoryProgress(progress: StoryProgressEntity)

    // Game scores
    @Query("SELECT * FROM game_scores")
    fun observeGameScores(): Flow<List<GameScoreEntity>>

    @Query("SELECT * FROM game_scores WHERE gameId = :gameId LIMIT 1")
    suspend fun getGameScore(gameId: String): GameScoreEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGameScore(score: GameScoreEntity)

    // Daily activity (for Weekly Parent Report)
    @Query("SELECT * FROM daily_activity ORDER BY dateKey DESC LIMIT 30")
    fun observeRecentDailyActivity(): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyActivity(dateKey: String): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)

    // Unlocked stickers
    @Query("SELECT * FROM unlocked_stickers ORDER BY unlockedAt DESC")
    fun observeUnlockedStickers(): Flow<List<UnlockedStickerEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSticker(sticker: UnlockedStickerEntity)

    // Reset all progress (for parents)
    @Query("DELETE FROM learned_items")
    suspend fun clearLearnedItems()

    @Query("DELETE FROM story_progress")
    suspend fun clearStoryProgress()

    @Query("DELETE FROM game_scores")
    suspend fun clearGameScores()

    @Query("DELETE FROM daily_activity")
    suspend fun clearDailyActivity()

    @Query("DELETE FROM unlocked_stickers")
    suspend fun clearUnlockedStickers()
}
