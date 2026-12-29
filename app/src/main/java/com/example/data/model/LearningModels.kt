package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

data class FlashcardCategory(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val emoji: String,
    val accentColor: Color,
    val containerColor: Color,
    val itemType: String, // "arabic_letter", "english_letter", "number", "word"
    val items: List<FlashcardItem>
)

data class FlashcardItem(
    val id: String,
    val symbol: String,       // Large letter / number / emoji
    val emoji: String,        // Fun cartoon visual
    val titleAr: String,      // Arabic word / letter name
    val titleEn: String,      // English word / letter name
    val pronunciationAr: String,
    val pronunciationEn: String,
    val exampleAr: String,
    val exampleEn: String,
    val speakAr: String,
    val speakEn: String,
    val colorSwatch: Color? = null,
    val countValue: Int? = null
)

data class StoryItem(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val summaryAr: String,
    val moralAr: String,
    val durationLabel: String,
    val emoji: String,
    @DrawableRes val coverRes: Int,
    val accentColor: Color,
    val containerColor: Color,
    val pages: List<StoryPage>
)

data class StoryPage(
    val emoji: String,
    val textAr: String,
    val textEn: String,
    val bgTint: Color,
    @DrawableRes val imageRes: Int
)

data class StickerItem(
    val id: String,
    val emoji: String,
    val nameAr: String,
    val nameEn: String,
    val costStars: Int,
    val accentColor: Color
)

data class BadgeDefinition(
    val id: String,
    val emoji: String,
    val titleAr: String,
    val descAr: String,
    val accentColor: Color,
    val target: Int,
    val progressProvider: (ProgressSnapshot) -> Int
)

data class ProgressSnapshot(
    val totalEarnedStars: Int,
    val streakDays: Int,
    val learnedArabicLetters: Int,
    val learnedEnglishLetters: Int,
    val learnedNumbers: Int,
    val learnedWords: Int,
    val completedStories: Int,
    val totalGamesPlayed: Int,
    val unlockedStickers: Int
) {
    val totalLearnedItems: Int
        get() = learnedArabicLetters + learnedEnglishLetters + learnedNumbers + learnedWords
}

data class GameDefinition(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val descAr: String,
    val emoji: String,
    val accentColor: Color,
    val containerColor: Color
)

data class ChildLevel(
    val level: Int,
    val titleAr: String,
    val emoji: String,
    val minStars: Int,
    val nextLevelStars: Int
)

object LevelHelper {
    private val levels = listOf(
        ChildLevel(1, "مستكشف صغير", "🌱", 0, 50),
        ChildLevel(2, "نجم لامع", "⭐", 50, 130),
        ChildLevel(3, "صديق الحروف", "📚", 130, 250),
        ChildLevel(4, "بطل القصص", "🦁", 250, 400),
        ChildLevel(5, "عبقري اللغات", "🚀", 400, 600),
        ChildLevel(6, "ملك المعرفة", "👑", 600, 1000)
    )

    fun forStars(totalEarnedStars: Int): ChildLevel {
        return levels.lastOrNull { totalEarnedStars >= it.minStars } ?: levels.first()
    }
}
