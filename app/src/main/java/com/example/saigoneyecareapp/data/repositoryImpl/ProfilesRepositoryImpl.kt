package com.example.saigoneyecareapp.data.repositoryImpl

import com.example.saigoneyecareapp.core.network.ProfileApi
import com.example.saigoneyecareapp.core.network.ProfileResponse
import com.example.saigoneyecareapp.domain.model.Profile
import com.example.saigoneyecareapp.domain.repository.ProfilesRepository
import javax.inject.Inject

class ProfilesRepositoryImpl @Inject constructor(
    private val profileApi: ProfileApi
) : ProfilesRepository {

    override suspend fun getProfile(userId: String): Result<Profile> {
        return try {
            val response = profileApi.getProfile(userId)
            if (response.isSuccessful) {
                val body = response.body()!!
                Result.success(body.toProfile())
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateProfile(
        userId: String,
        fullName: String,
        email: String,
        profileImageUrl: String?
    ): Result<Profile> {
        return try {
            val response = profileApi.updateProfile(
                userId,
                com.example.saigoneyecareapp.core.network.UpdateProfileRequest(
                    fullName, email, profileImageUrl
                )
            )
            if (response.isSuccessful) {
                val body = response.body()!!
                Result.success(body.toProfile())
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Extension function map ProfileResponse -> Profile
    private fun ProfileResponse.toProfile() = Profile(
        id = id,
        userId = userId,
        fullName = fullName,
        email = email,
        profileImageUrl = profileImageUrl
    )
}
