package com.example.resq.utils

import com.example.resq.data.model.VitalStatus
import com.example.resq.data.model.VitalType

object VitalStatusCalculator {
    fun getStatus(vitalType: VitalType, value: Double, value2: Double? = null): VitalStatus {
        return when (vitalType) {
            VitalType.HEART_RATE -> {
                when {
                    value < 60 || value > 100 -> VitalStatus.CAUTION
                    value < 50 || value > 120 -> VitalStatus.CRITICAL
                    else -> VitalStatus.NORMAL
                }
            }
            VitalType.BLOOD_PRESSURE -> {
                val systolic = value
                val diastolic = value2 ?: 0.0
                when {
                    systolic >= 180 || diastolic >= 120 -> VitalStatus.CRITICAL
                    systolic >= 140 || diastolic >= 90 -> VitalStatus.CAUTION
                    systolic < 90 || diastolic < 60 -> VitalStatus.CAUTION
                    else -> VitalStatus.NORMAL
                }
            }
            VitalType.TEMPERATURE -> {
                when {
                    value < 95.0 || value > 100.4 -> VitalStatus.CRITICAL
                    value < 97.0 || value > 99.5 -> VitalStatus.CAUTION
                    else -> VitalStatus.NORMAL
                }
            }
            VitalType.OXYGEN -> {
                when {
                    value < 90 -> VitalStatus.CRITICAL
                    value < 95 -> VitalStatus.CAUTION
                    else -> VitalStatus.NORMAL
                }
            }
            VitalType.RESPIRATORY_RATE -> {
                when {
                    value < 12 || value > 20 -> VitalStatus.CAUTION
                    value < 10 || value > 24 -> VitalStatus.CRITICAL
                    else -> VitalStatus.NORMAL
                }
            }
            VitalType.BLOOD_GLUCOSE -> {
                when {
                    value < 70 || value > 180 -> VitalStatus.CRITICAL
                    value < 80 || value > 140 -> VitalStatus.CAUTION
                    else -> VitalStatus.NORMAL
                }
            }
            VitalType.WEIGHT -> VitalStatus.NORMAL // Weight doesn't have critical status
        }
    }
    
    fun getStatusColor(status: VitalStatus): Long {
        return when (status) {
            VitalStatus.NORMAL -> 0xFF4CAF50 // Green
            VitalStatus.CAUTION -> 0xFFFFC107 // Yellow/Amber
            VitalStatus.CRITICAL -> 0xFFF44336 // Red
        }
    }
}

