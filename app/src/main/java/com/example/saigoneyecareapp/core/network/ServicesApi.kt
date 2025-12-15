package com.example.saigoneyecareapp.core.network

import com.example.saigoneyecareapp.domain.model.Service
import retrofit2.http.GET
import retrofit2.http.Path

interface ServicesApi {

    // Lấy toàn bộ dịch vụ
    @GET("services")
    suspend fun getServices(): List<Service>

    // Lấy chi tiết dịch vụ theo ID
    @GET("services/{id}")
    suspend fun getService(@Path("id") id: String): Service
}
