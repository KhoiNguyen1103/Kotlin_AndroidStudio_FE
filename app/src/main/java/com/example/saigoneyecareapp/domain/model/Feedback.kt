package com.example.saigoneyecareapp.domain.model
/**
 * Feedback - Đánh giá & phản hồi
 */
import kotlinx.serialization.Serializable

@Serializable
data class Feedback(
    val id: String,
    val userId: String,
    val serviceId: String,
    val rating: Int,
    val content: String,
    val adminReply: String? = null,
    val createdDate: String,
    val userName: String = "",      // lấy từ BE trả về
    val serviceName: String = ""    // lấy từ BE trả về
)

data class CreateFeedbackRequest(
    val userId: String,
    val serviceId: String,
    val rating: Int,
    val content: String
)