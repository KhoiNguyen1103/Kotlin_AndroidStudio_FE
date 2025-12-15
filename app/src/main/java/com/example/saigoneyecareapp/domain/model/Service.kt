package com.example.saigoneyecareapp.domain.model

data class Service(
    val id: String,
    val name: String,
    val category: String,
    val imageUrl: String? = null,
    val description: String,
    val price: String? = null,
    val duration: String? = null
)
