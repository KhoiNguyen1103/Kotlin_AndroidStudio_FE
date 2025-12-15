package com.example.saigoneyecareapp.domain.repository

import com.example.saigoneyecareapp.core.network.UserResponse

interface UsersRepository {
    suspend fun login(email: String, password: String): Result<UserResponse>
    suspend fun register(fullName: String, email: String, phone: String, password: String): Result<UserResponse>
}
