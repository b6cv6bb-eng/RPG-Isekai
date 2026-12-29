package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SaveSlotDao {
    @Query("SELECT * FROM save_slots ORDER BY updatedAtMillis DESC")
    fun observeAllSaves(): Flow<List<SaveSlotEntity>>

    @Query("SELECT COUNT(*) FROM save_slots")
    fun observeSaveCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM save_slots")
    suspend fun getSaveCount(): Int

    @Query("SELECT * FROM save_slots WHERE id = :id LIMIT 1")
    suspend fun getSaveById(id: Long): SaveSlotEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSave(save: SaveSlotEntity): Long

    @Query("DELETE FROM save_slots WHERE id = :id")
    suspend fun deleteSaveById(id: Long)
}
