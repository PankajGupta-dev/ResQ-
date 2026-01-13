package com.example.resq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.resq.data.model.Concern
import com.example.resq.data.repository.ConcernRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ConcernViewModel(private val repository: ConcernRepository) : ViewModel() {
    val concerns: StateFlow<List<Concern>> = repository.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addConcern(name: String, phoneNumber: String) {
        viewModelScope.launch {
            repository.insert(Concern(name = name, phoneNumber = phoneNumber))
        }
    }

    fun deleteConcern(id: Int) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }
}

class ConcernViewModelFactory(private val repository: ConcernRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ConcernViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ConcernViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
