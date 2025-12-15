package com.example.saigoneyecareapp.domain.model

data class ChatMessage(
    val id: String = "",               // default empty id
    val content: String,
    val senderId: String = "",         // default empty
    val senderName: String = "",       // default empty
    val timestamp: Long = System.currentTimeMillis(),
    val isFromUser: Boolean,
    val messageType: MessageType = MessageType.TEXT
)

enum class MessageType {
    TEXT,
    BOOKING_LINK,
    FAQ_SUGGESTION
}

data class FAQ(
    val id: String,
    val question: String,
    val answer: String,
    val category: String,
    val keywords: List<String> = emptyList()
)
