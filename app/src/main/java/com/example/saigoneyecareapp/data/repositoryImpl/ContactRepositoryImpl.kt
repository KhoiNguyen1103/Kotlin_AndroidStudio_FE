package com.example.saigoneyecareapp.data.repositoryImpl

import com.example.saigoneyecareapp.core.network.ContactsApi
import com.example.saigoneyecareapp.domain.model.Contact
import com.example.saigoneyecareapp.domain.model.CreateContactRequest
import com.example.saigoneyecareapp.domain.model.UpdateContactRequest
import com.example.saigoneyecareapp.domain.repository.ContactRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactRepositoryImpl @Inject constructor(
    private val api: ContactsApi
) : ContactRepository {

    override suspend fun createContact(request: CreateContactRequest): Boolean =
        try {
            val contact = api.createContact(request)
            contact.id.isNotEmpty() // Nếu server trả về id thì coi là thành công
        } catch (e: Exception) {
            false
        }

    override suspend fun getAllContacts(): List<Contact> =
        try {
            api.getAllContacts()
        } catch (e: Exception) {
            emptyList()
        }

    override suspend fun getContactById(id: String): Contact? =
        try {
            api.getContactById(id)
        } catch (e: Exception) {
            null
        }

    override suspend fun updateContact(id: String, request: CreateContactRequest): Boolean =
        try {
            val updateRequest = UpdateContactRequest(
                name = request.name,
                email = request.email,
                message = request.message
            )
            api.updateContact(id, updateRequest)
        } catch (e: Exception) {
            false
        }

    override suspend fun deleteContact(id: String): Boolean =
        try {
            api.deleteContact(id)
        } catch (e: Exception) {
            false
        }
}
