package com.example.saigoneyecareapp.domain.repository

import com.example.saigoneyecareapp.domain.model.ChatMessage
import com.example.saigoneyecareapp.domain.model.FAQ
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun sendMessage (message: ChatMessage): Boolean

    fun getChatMessages(): Flow<List<ChatMessage>>

    suspend fun getFAQs(): List<FAQ>

    suspend fun searchFAQ(query: String): List<FAQ>
}