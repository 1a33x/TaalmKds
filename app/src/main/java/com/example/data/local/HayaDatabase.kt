package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LearnedItemEntity::class,
        StoryProgressEntity::class,
        GameScoreEntity::class,
        DailyActivityEntity::class,
        UnlockedStickerEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HayaDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var INSTANCE: HayaDatabase? = null

        fun getInstance(context: Context): HayaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HayaDatabase::class.java,
                    "haya_ya_saghiri.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
