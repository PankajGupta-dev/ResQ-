package com.example.resq.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.resq.data.dao.ConcernDao
import com.example.resq.data.dao.ProfileDao
import com.example.resq.data.dao.VitalRecordDao
import com.example.resq.data.model.Concern
import com.example.resq.data.model.Profile
import com.example.resq.data.model.VitalRecord

@Database(
    entities = [VitalRecord::class, Profile::class, Concern::class],
    version = 3,
    exportSchema = false
)
abstract class ResQDatabase : RoomDatabase() {
    abstract fun vitalRecordDao(): VitalRecordDao
    abstract fun profileDao(): ProfileDao
    abstract fun concernDao(): ConcernDao
    
    companion object {
        @Volatile
        private var INSTANCE: ResQDatabase? = null
        
        fun getDatabase(context: Context): ResQDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ResQDatabase::class.java,
                    "resq_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
