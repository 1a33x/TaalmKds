package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "learned_items")
data class LearnedItemEntity(
    @PrimaryKey val itemId: String,
    val categoryId: String,
    val labelAr: String,
    val labelEn: String,
    /** One of: "arabic_letter", "english_letter", "number", "word" */
    val itemType: String,
    val learnedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "story_progress")
data class StoryProgressEntity(
    @PrimaryKey val storyId: String,
    val completed: Boolean,
    val lastPageIndex: Int,
    val completedCount: Int,
    val lastReadAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "game_scores")
data class GameScoreEntity(
    @PrimaryKey val gameId: String,
    val bestScore: Int,
    val timesPlayed: Int,
    val totalStarsEarned: Int,
    val correctAnswers: Int,
    val totalAnswers: Int,
    val lastPlayedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_activity")
data class DailyActivityEntity(
    @PrimaryKey val dateKey: String,
    val starsEarned: Int = 0,
    val itemsLearned: Int = 0,
    val storiesRead: Int = 0,
    val gamesPlayed: Int = 0,
    val correctAnswers: Int = 0,
    val totalAnswers: Int = 0
)

@Entity(tableName = "unlocked_stickers")
data class UnlockedStickerEntity(
    @PrimaryKey val stickerId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)
