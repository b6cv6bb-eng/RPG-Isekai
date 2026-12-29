package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SaveSlotEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AethermarkDatabase : RoomDatabase() {
    abstract fun saveSlotDao(): SaveSlotDao

    companion object {
        @Volatile
        private var instance: AethermarkDatabase? = null

        fun getInstance(context: Context): AethermarkDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AethermarkDatabase::class.java,
                    "aethermark_chronicles.db"
                ).build().also { instance = it }
            }
        }
    }
}
