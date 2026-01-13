package com.example.resq.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "concern")
data class Concern(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phoneNumber: String
)
