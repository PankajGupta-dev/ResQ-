package com.example.resq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.resq.data.model.VitalRecord
import com.example.resq.data.model.VitalType
import com.example.resq.data.repository.VitalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(private val repository: VitalRepository) : ViewModel() {
    
    private val _latestRecords = MutableStateFlow<Map<VitalType, VitalRecord?>>(emptyMap())
    val latestRecords: StateFlow<Map<VitalType, VitalRecord?>> = _latestRecords.asStateFlow()
    
    init {
        loadLatestRecords()
    }
    
    private fun loadLatestRecords() {
        viewModelScope.launch {
            val records = mutableMapOf<VitalType, VitalRecord?>()
            VitalType.values().forEach { type ->
                records[type] = repository.getLatestRecord(type)
            }
            _latestRecords.value = records
        }
    }
    
    fun refresh() {
        loadLatestRecords()
    }
}

