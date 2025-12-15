package com.example.saigoneyecareapp.data.repositoryImpl

import com.example.saigoneyecareapp.core.network.FeedbacksApi
import com.example.saigoneyecareapp.domain.model.CreateFeedbackRequest
import com.example.saigoneyecareapp.domain.model.Feedback
import com.example.saigoneyecareapp.domain.repository.FeedbackRepository
import javax.inject.Inject
import javax.inject.Singleton

class FeedbackRepositoryImpl @Inject constructor(
    private val api: FeedbacksApi // dùng interface Retrofit
) : FeedbackRepository {

    override suspend fun submitFeedback(request: CreateFeedbackRequest): Boolean {
        return try {
            api.submitFeedback(request)
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun getAllFeedback(): List<Feedback> {
        return try {
            api.getAllFeedback()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getFeedbackByService(serviceId: String): List<Feedback> {
        return try {
            api.getFeedbackByService(serviceId)
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getFeedbackById(id: String): Feedback? {
        return try {
            api.getFeedbackById(id)
        } catch (e: Exception) {
            null
        }
    }
}

