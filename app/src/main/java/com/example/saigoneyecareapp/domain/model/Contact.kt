package com.example.saigoneyecareapp.domain.model

import kotlinx.serialization.Serializable
@Serializable
data class Contact(
    val id: String,
    val name: String,
    val email: String,
    val message: String,
    val timestamp: Long
)

@Serializable
data class CreateContactRequest(
    val name: String,
    val email: String,
    val message: String
)

@Serializable
data class UpdateContactRequest(
    val name: String? = null,
    val email: String? = null,
    val message: String? = null
)