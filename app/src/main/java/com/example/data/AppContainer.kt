package com.example.data

import android.content.Context
import com.example.data.local.AethermarkDatabase
import com.example.data.repository.RoomSaveRepository
import com.example.data.repository.SaveRepository

class AppContainer(context: Context) {
    private val database: AethermarkDatabase by lazy {
        AethermarkDatabase.getInstance(context)
    }

    val saveRepository: SaveRepository by lazy {
        RoomSaveRepository(database.saveSlotDao())
    }
}
