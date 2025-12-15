package com.example.saigoneyecareapp.domain.repository

import com.example.saigoneyecareapp.domain.model.Contact
import com.example.saigoneyecareapp.domain.model.CreateContactRequest

interface ContactRepository {
    suspend fun createContact(request: CreateContactRequest): Boolean
    suspend fun getAllContacts(): List<Contact>
    suspend fun getContactById(id: String): Contact?
    suspend fun updateContact(id: String, request: CreateContactRequest): Boolean
    suspend fun deleteContact(id: String): Boolean
}
