package com.example.scanqr.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QrHistoryDao {

    @Query("SELECT * FROM qr_history ORDER BY timestamp DESC")
    fun getAll(): Flow<List<QrHistory>>

    @Insert
    suspend fun insert(item: QrHistory): Long

    @Delete
    suspend fun delete(item: QrHistory)

    @Query("DELETE FROM qr_history")
    suspend fun clearAll()
}
