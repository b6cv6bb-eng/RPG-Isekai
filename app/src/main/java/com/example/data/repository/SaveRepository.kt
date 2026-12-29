package com.example.data.repository

import com.example.data.local.SaveSlotDao
import com.example.data.local.SaveSlotEntity
import com.example.data.model.ProtagonistDraft
import com.example.data.model.SaveSlot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface SaveRepository {
    val savedGames: Flow<List<SaveSlot>>
    val savedGamesCount: Flow<Int>
    suspend fun hasSavedGames(): Boolean
    suspend fun getSaveSlotById(id: Long): SaveSlot?
    suspend fun savePreparedProtagonist(protagonist: ProtagonistDraft): Long
    suspend fun deleteSaveSlot(id: Long)
}

class RoomSaveRepository(
    private val saveSlotDao: SaveSlotDao
) : SaveRepository {

    override val savedGames: Flow<List<SaveSlot>> =
        saveSlotDao.observeAllSaves().map { entities ->
            entities.map { it.toDomain() }
        }

    override val savedGamesCount: Flow<Int> = saveSlotDao.observeSaveCount()

    override suspend fun hasSavedGames(): Boolean = saveSlotDao.getSaveCount() > 0

    override suspend fun getSaveSlotById(id: Long): SaveSlot? =
        saveSlotDao.getSaveById(id)?.toDomain()

    override suspend fun savePreparedProtagonist(protagonist: ProtagonistDraft): Long {
        val entity = SaveSlotEntity.fromProtagonist(protagonist)
        return saveSlotDao.insertSave(entity)
    }

    override suspend fun deleteSaveSlot(id: Long) {
        saveSlotDao.deleteSaveById(id)
    }
}
