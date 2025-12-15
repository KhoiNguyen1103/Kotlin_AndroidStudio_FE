package com.example.saigoneyecareapp.core.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Request data classes
data class LoginRequest(val email: String, val password: String)
data class RegisterRequest(val fullName: String, val email: String, val phone: String, val password: String)

// Response data class
data class UserResponse(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String?,
    val token: String
)

interface UsersApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<UserResponse>

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<UserResponse>
}
