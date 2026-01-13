package com.example.resq.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "vital_records")
data class VitalRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val vitalType: VitalType,
    val value: Double,
    val value2: Double? = null, // For blood pressure (systolic/diastolic)
    val unit: String,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String? = null
)

