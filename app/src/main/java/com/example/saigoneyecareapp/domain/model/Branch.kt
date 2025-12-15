package com.example.saigoneyecareapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Branch(
    val id: String,             // UUID từ BE
    val name: String,
    val address: String,
    val imageUrl: String? = null,
    val latitude: Double,
    val longitude: Double,
    val hours: String,
    val phone: String,
    val email: String,
    val description: String = ""
)
