package com.example.saigoneyecareapp.core.network

import com.example.saigoneyecareapp.domain.model.Branch
import retrofit2.http.GET
import retrofit2.http.Path

interface BranchesApi {
    @GET("branches")
    suspend fun getBranches(): List<Branch>

    @GET("branches/{id}")
    suspend fun getBranch(@Path("id") id: String): Branch
}