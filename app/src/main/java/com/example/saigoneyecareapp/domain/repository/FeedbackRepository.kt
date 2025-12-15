package com.example.saigoneyecareapp.domain.repository

import com.example.saigoneyecareapp.domain.model.CreateFeedbackRequest
import com.example.saigoneyecareapp.domain.model.Feedback


interface FeedbackRepository {
    suspend fun submitFeedback(request: CreateFeedbackRequest): Boolean
    suspend fun getAllFeedback(): List<Feedback>
    suspend fun getFeedbackByService(serviceId: String): List<Feedback>
    suspend fun getFeedbackById(id: String): Feedback?
}
