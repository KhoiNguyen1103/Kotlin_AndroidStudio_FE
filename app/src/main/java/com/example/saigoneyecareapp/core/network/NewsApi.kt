package com.example.saigoneyecareapp.core.network

import com.example.saigoneyecareapp.domain.model.News
import com.example.saigoneyecareapp.domain.model.NewsCategory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface NewsApi {

    @GET("/news")
    suspend fun getAllNews(): List<News>

    @GET("/news")
    suspend fun getNewsByCategory(@Query("category") categoryId: String): List<News>

    @GET("/news/{id}")
    suspend fun getNewsById(@Path("id") id: String): News

    @GET("/news")
    suspend fun getFeatureNews(@Query("featured") featured: Boolean = true): List<News>

    @GET("/news-categories")
    suspend fun getCategories(): List<NewsCategory>

    @GET("/news")
    suspend fun searchNews(@Query("search") query: String): List<News>
}

