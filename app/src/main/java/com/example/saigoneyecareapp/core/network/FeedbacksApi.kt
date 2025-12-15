package com.example.saigoneyecareapp.core.network

import com.example.saigoneyecareapp.domain.model.CreateFeedbackRequest
import com.example.saigoneyecareapp.domain.model.Feedback
import retrofit2.http.*

interface FeedbacksApi {

    @GET("feedbacks")
    suspend fun getAllFeedback(): List<Feedback>

    @GET("feedbacks/{id}")
    suspend fun getFeedbackById(@Path("id") id: String): Feedback?

    @GET("feedbacks/service/{serviceId}")
    suspend fun getFeedbackByService(@Path("serviceId") serviceId: String): List<Feedback>

    @POST("feedbacks")
    suspend fun submitFeedback(@Body request: CreateFeedbackRequest): Feedback
}
