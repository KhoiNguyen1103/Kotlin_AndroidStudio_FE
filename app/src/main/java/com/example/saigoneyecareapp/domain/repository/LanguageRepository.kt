package com.example.saigoneyecareapp.domain.repository

import android.content.Context

interface LanguageRepository {
    fun setLanguage(context: Context, languageCode: String)
    fun getLanguage(context: Context): String
    fun getSupportedLanguages(): List<Language>
}

data class Language(
    val code: String,
    val displayName: String
)
