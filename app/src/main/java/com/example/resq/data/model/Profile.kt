package com.example.resq.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile")
data class Profile(
    @PrimaryKey val id: Int = 1, // Using a fixed ID for a single-user profile
    val name: String,
    val age: String,
    val bloodType: String,
    val emergencyContact: String,
    val medicalConditions: String,
    val medications: String
)
