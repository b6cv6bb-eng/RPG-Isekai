package com.example.data

import android.content.Context
import com.example.audio.GameAudioManager
import com.example.data.local.AethermarkDatabase
import com.example.data.repository.RoomSaveRepository
import com.example.data.repository.SaveRepository
import com.example.data.repository.SettingsRepository

class AppContainer(context: Context) {
    private val database: AethermarkDatabase by lazy {
        AethermarkDatabase.getInstance(context)
    }

    val saveRepository: SaveRepository by lazy {
        RoomSaveRepository(database.saveSlotDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(context)
    }

    val audioManager: GameAudioManager by lazy {
        GameAudioManager()
    }
}
