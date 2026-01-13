package com.example.resq.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.resq.data.model.Concern
import kotlinx.coroutines.flow.Flow

@Dao
interface ConcernDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(concern: Concern)

    @Query("SELECT * FROM concern")
    fun getAll(): Flow<List<Concern>>

    @Query("DELETE FROM concern WHERE id = :id")
    suspend fun delete(id: Int)
}
