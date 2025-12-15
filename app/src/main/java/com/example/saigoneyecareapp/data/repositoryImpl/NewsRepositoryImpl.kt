package com.example.saigoneyecareapp.data.repositoryImpl

import com.example.saigoneyecareapp.core.network.NewsApi
import com.example.saigoneyecareapp.domain.model.News
import com.example.saigoneyecareapp.domain.model.NewsCategory
import com.example.saigoneyecareapp.domain.repository.NewsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NewsRepositoryImpl @Inject constructor(
    private val api: NewsApi
) : NewsRepository {

    override suspend fun getAllNews(): List<News> =
        try { api.getAllNews() } catch (e: Exception) { emptyList() }

    override suspend fun getNewsByCategory(categoryId: String): List<News> =
        try { api.getNewsByCategory(categoryId) } catch (e: Exception) { emptyList() }

    override suspend fun getNewsById(id: String): News? =
        try { api.getNewsById(id) } catch (e: Exception) { null }

    override suspend fun getFeatureNews(): List<News> =
        try { api.getFeatureNews() } catch (e: Exception) { emptyList() }

    override suspend fun getCategories(): List<NewsCategory> =
        try { api.getCategories() } catch (e: Exception) { emptyList() }

    override suspend fun searchNews(query: String): List<News> =
        try { api.searchNews(query) } catch (e: Exception) { emptyList() }
}
