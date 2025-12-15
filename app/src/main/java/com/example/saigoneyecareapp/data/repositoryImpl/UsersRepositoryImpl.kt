package com.example.saigoneyecareapp.data.repositoryImpl

import com.example.saigoneyecareapp.core.network.LoginRequest
import com.example.saigoneyecareapp.core.network.RegisterRequest
import com.example.saigoneyecareapp.core.network.UserResponse
import com.example.saigoneyecareapp.core.network.UsersApi
import com.example.saigoneyecareapp.domain.repository.UsersRepository
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import kotlin.Result

class UsersRepositoryImpl @Inject constructor(
    private val api: UsersApi
) : UsersRepository {

    override suspend fun login(email: String, password: String): Result<UserResponse> {
        return try {
            val response = api.login(LoginRequest(email, password))
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Empty response from server"))
            } else {
                Result.failure(Exception("Login failed: ${response.code()}"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error: ${e.localizedMessage}"))
        } catch (e: HttpException) {
            Result.failure(Exception("HTTP error: ${e.localizedMessage}"))
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<UserResponse> {
        return try {
            val response = api.register(RegisterRequest(fullName, email, phone, password))
            if (response.isSuccessful) {
                response.body()?.let { Result.success(it) }
                    ?: Result.failure(Exception("Empty response from server"))
            } else {
                Result.failure(Exception("Register failed: ${response.code()}"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("Network error: ${e.localizedMessage}"))
        } catch (e: HttpException) {
            Result.failure(Exception("HTTP error: ${e.localizedMessage}"))
        }
    }
}
