package com.example.resq.data.dao

import androidx.room.*
import com.example.resq.data.model.VitalRecord
import com.example.resq.data.model.VitalType
import kotlinx.coroutines.flow.Flow

@Dao
interface VitalRecordDao {
    @Query("SELECT * FROM vital_records WHERE vitalType = :type ORDER BY timestamp DESC")
    fun getRecordsByType(type: VitalType): Flow<List<VitalRecord>>
    
    @Query("SELECT * FROM vital_records WHERE vitalType = :type ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestRecord(type: VitalType): VitalRecord?
    
    @Query("SELECT * FROM vital_records ORDER BY timestamp DESC")
    fun getAllRecords(): Flow<List<VitalRecord>>
    
    @Query("SELECT * FROM vital_records WHERE vitalType = :type AND timestamp >= :startTime AND timestamp <= :endTime ORDER BY timestamp ASC")
    suspend fun getRecordsByTypeAndTimeRange(
        type: VitalType,
        startTime: Long,
        endTime: Long
    ): List<VitalRecord>
    
    @Insert
    suspend fun insert(record: VitalRecord): Long
    
    @Update
    suspend fun update(record: VitalRecord)
    
    @Delete
    suspend fun delete(record: VitalRecord)
    
    @Query("DELETE FROM vital_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}

