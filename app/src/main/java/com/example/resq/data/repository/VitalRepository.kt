package com.example.resq.data.repository

import com.example.resq.data.dao.VitalRecordDao
import com.example.resq.data.model.VitalRecord
import com.example.resq.data.model.VitalType
import kotlinx.coroutines.flow.Flow

class VitalRepository(private val vitalRecordDao: VitalRecordDao) {
    fun getAllRecords(): Flow<List<VitalRecord>> = vitalRecordDao.getAllRecords()
    
    fun getRecordsByType(type: VitalType): Flow<List<VitalRecord>> = 
        vitalRecordDao.getRecordsByType(type)
    
    suspend fun getLatestRecord(type: VitalType): VitalRecord? = 
        vitalRecordDao.getLatestRecord(type)
    
    suspend fun getRecordsByTypeAndTimeRange(
        type: VitalType,
        startTime: Long,
        endTime: Long
    ): List<VitalRecord> = vitalRecordDao.getRecordsByTypeAndTimeRange(type, startTime, endTime)
    
    suspend fun insertRecord(record: VitalRecord): Long = vitalRecordDao.insert(record)
    
    suspend fun updateRecord(record: VitalRecord) = vitalRecordDao.update(record)
    
    suspend fun deleteRecord(record: VitalRecord) = vitalRecordDao.delete(record)
}

