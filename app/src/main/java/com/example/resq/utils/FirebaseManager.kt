package com.example.resq.utils

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class Vitals(
    val BodyTemperature: Double = 85.0,
    val ECG: Int = 0,
    val HeartRate: Int = 150,
    val SpO2: Int = 99,
    val Timestamp: Long = 19840L
)

object FirebaseManager {
    private val database = FirebaseDatabase.getInstance()
    private val vitalsRef = database.getReference("patient1")

    fun getVitals(): Flow<Vitals> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                try {
                    val vitals = snapshot.getValue(Vitals::class.java)
                    if (vitals != null) {
                        trySend(vitals)
                    }
                } catch (e: Exception) {
                    // Handle parsing error
                }
            }

            override fun onCancelled(error: DatabaseError) {
                // Handle error
            }
        }
        vitalsRef.addValueEventListener(listener)
        awaitClose { vitalsRef.removeEventListener(listener) }
    }
}
