package com.example.saigoneyecareapp.domain.repository

import com.example.saigoneyecareapp.domain.model.Profile


interface ProfilesRepository {
    suspend fun getProfile(userId: String): Result<Profile>
    suspend fun updateProfile(userId: String, fullName: String, email: String, profileImageUrl: String?): Result<Profile>
}