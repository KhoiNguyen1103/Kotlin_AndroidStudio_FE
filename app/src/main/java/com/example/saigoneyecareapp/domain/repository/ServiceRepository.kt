package com.example.saigoneyecareapp.domain.repository

import com.example.saigoneyecareapp.domain.model.Service
interface ServicesRepository {
    suspend fun getServices(): List<Service>
    suspend fun getServiceById(id: String): Service?
}