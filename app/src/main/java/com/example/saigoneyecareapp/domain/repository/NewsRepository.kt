package com.example.saigoneyecareapp.domain.repository

import com.example.saigoneyecareapp.domain.model.News
import com.example.saigoneyecareapp.domain.model.NewsCategory

interface NewsRepository {
    suspend fun getAllNews(): List<News>
    suspend fun getNewsByCategory(categoryId: String): List<News>
    suspend fun getNewsById(id: String): News?         // đổi tên cho rõ ràng
    suspend fun getFeatureNews(): List<News>
    suspend fun getCategories(): List<NewsCategory>
    suspend fun searchNews(query: String): List<News>
}