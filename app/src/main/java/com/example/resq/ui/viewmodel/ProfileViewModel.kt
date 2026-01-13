package com.example.resq.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.resq.data.model.Profile
import com.example.resq.data.repository.ProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: ProfileRepository) : ViewModel() {
    val profile: StateFlow<Profile?> = repository.getProfile()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    fun saveProfile(
        name: String,
        age: String,
        bloodType: String,
        emergencyContact: String,
        medicalConditions: String,
        medications: String
    ) {
        viewModelScope.launch {
            val newProfile = Profile(
                name = name,
                age = age,
                bloodType = bloodType,
                emergencyContact = emergencyContact,
                medicalConditions = medicalConditions,
                medications = medications,
            )
            repository.insertOrUpdate(newProfile)
        }
    }
}

class ProfileViewModelFactory(private val repository: ProfileRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
