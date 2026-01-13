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

class VitalDetailViewModel(
    private val repository: VitalRepository,
    val vitalType: VitalType
) : ViewModel() {
    
    val records: StateFlow<List<VitalRecord>> = repository.getRecordsByType(vitalType) as StateFlow<List<VitalRecord>>
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    fun insertRecord(record: VitalRecord) {
        viewModelScope.launch {
            try {
                _isLoading.value = true
                repository.insertRecord(record)
                _errorMessage.value = null
            } catch (e: Exception) {
                _errorMessage.value = "Failed to save record: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun deleteRecord(record: VitalRecord) {
        viewModelScope.launch {
            try {
                repository.deleteRecord(record)
            } catch (e: Exception) {
                _errorMessage.value = "Failed to delete record: ${e.message}"
            }
        }
    }
}

