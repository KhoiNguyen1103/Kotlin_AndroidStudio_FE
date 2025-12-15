package com.example.saigoneyecareapp.core.network

import com.example.saigoneyecareapp.domain.model.Contact
import com.example.saigoneyecareapp.domain.model.CreateContactRequest
import com.example.saigoneyecareapp.domain.model.UpdateContactRequest
import retrofit2.http.*

interface ContactsApi {

    // Tạo contact mới
    @POST("/contacts")
    suspend fun createContact(@Body request: CreateContactRequest): Contact

    // Lấy tất cả contact
    @GET("/contacts")
    suspend fun getAllContacts(): List<Contact>

    // Lấy contact theo ID
    @GET("/contacts/{id}")
    suspend fun getContactById(@Path("id") id: String): Contact

    // Cập nhật contact theo ID
    @PUT("/contacts/{id}")
    suspend fun updateContact(
        @Path("id") id: String,
        @Body request: UpdateContactRequest
    ): Boolean

    // Xóa contact theo ID
    @DELETE("/contacts/{id}")
    suspend fun deleteContact(@Path("id") id: String): Boolean
}
