package com.example.saigoneyecareapp.domain.model

//New - Bai viet tin tuc/Blog

data class News(
    val id: String,
    val title: String,
    val shortDescription: String,
    val content: String,
    val imageUrl: String? = null,
    val categoryId: String?,
    val author: String = "Saigon Eye Care",
    val publishedDate: String,
    val views: Int = 0,
    val isFeatured: Boolean = false
)

//Category - Chu de tin tuc

data class NewsCategory(
    val id: String,
    val name: String,
    val icon: String? = null
)