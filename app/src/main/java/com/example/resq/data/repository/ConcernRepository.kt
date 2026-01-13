package com.example.resq.data.repository

import com.example.resq.data.dao.ConcernDao
import com.example.resq.data.model.Concern
import kotlinx.coroutines.flow.Flow

class ConcernRepository(private val concernDao: ConcernDao) {
    fun getAll(): Flow<List<Concern>> = concernDao.getAll()

    suspend fun insert(concern: Concern) {
        concernDao.insert(concern)
    }

    suspend fun delete(id: Int) {
        concernDao.delete(id)
    }
}
