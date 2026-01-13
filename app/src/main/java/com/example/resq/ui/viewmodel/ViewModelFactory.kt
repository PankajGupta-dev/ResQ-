package com.example.resq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.resq.data.model.VitalType
import com.example.resq.data.repository.VitalRepository

class DashboardViewModelFactory(
    private val repository: VitalRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class VitalDetailViewModelFactory(
    private val repository: VitalRepository,
    private val vitalType: VitalType
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VitalDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return VitalDetailViewModel(repository, vitalType) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

