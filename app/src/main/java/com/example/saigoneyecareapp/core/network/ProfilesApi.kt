package com.example.saigoneyecareapp.core.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

data class UpdateProfileRequest(
    val fullName: String,
    val email: String,
    val profileImageUrl: String? = null
)

data class ProfileResponse(
    val id: String,
    val userId: String,
    val fullName: String,
    val email: String,
    val profileImageUrl: String?
)

interface ProfileApi {
    @GET("profiles/{profileId}")
    suspend fun getProfile(@Path("profileId") profileId: String): Response<ProfileResponse>

    @PUT("profiles/{profileId}")
    suspend fun updateProfile(
        @Path("profileId") profileId: String,
        @Body request: UpdateProfileRequest
    ): Response<ProfileResponse>
}
