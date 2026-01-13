package com.example.resq.data.repository

import com.example.resq.data.dao.ProfileDao
import com.example.resq.data.model.Profile
import kotlinx.coroutines.flow.Flow

class ProfileRepository(private val profileDao: ProfileDao) {
    fun getProfile(): Flow<Profile?> = profileDao.getProfile()

    suspend fun insertOrUpdate(profile: Profile) {
        profileDao.insertOrUpdate(profile)
    }
}
