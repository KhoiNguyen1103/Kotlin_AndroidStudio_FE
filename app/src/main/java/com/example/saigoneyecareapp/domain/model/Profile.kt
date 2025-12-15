package com.example.saigoneyecareapp.domain.model

data class Profile(
    val id: String,                 // Profile ID
    val userId: String,             // User ID, bắt buộc
    val fullName: String,           // Họ và tên
    val email: String,              // Email
    val profileImageUrl: String? = null // URL avatar
)