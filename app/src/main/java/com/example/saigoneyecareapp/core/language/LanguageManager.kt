package com.example.saigoneyecareapp.core.language

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import java.util.Locale

object LanguageManager {
    private const val PREF_LANGUAGE = "language_preference"
    private const val KEY_LANGUAGE = "selected_language"

    /**
     * Lưu ngôn ngữ và áp dụng cho toàn app
     */
    fun setLanguage(context: Context, languageCode: String) {
        // Lưu ngôn ngữ vào SharedPreferences
        val prefs = context.getSharedPreferences(PREF_LANGUAGE, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, languageCode).apply()

        // Cập nhật locale
        applyLanguage(context, languageCode)
    }

    /**
     * Lấy ngôn ngữ đã chọn, mặc định là "vi"
     */
    fun getLanguage(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_LANGUAGE, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANGUAGE, "vi") ?: "vi"
    }

    /**
     * Áp dụng ngôn ngữ cho cấu hình hệ thống
     */
    fun applyLanguage(context: Context, languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val resources = context.resources
        val config = Configuration(resources.configuration)
        config.setLocale(locale)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            context.createConfigurationContext(config)
        } else {
            resources.updateConfiguration(config, resources.displayMetrics)
        }
    }
}
