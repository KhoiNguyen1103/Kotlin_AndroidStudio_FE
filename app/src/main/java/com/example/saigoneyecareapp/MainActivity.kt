package com.example.saigoneyecareapp

import android.os.Build
import android.os.Bundle
import android.os.LocaleList
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.saigoneyecareapp.data.repositoryImpl.LanguageRepositoryImpl
import com.example.saigoneyecareapp.ui.theme.SaigonEyeCareAppTheme
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // --- Set locale trước khi gọi super.onCreate ---
        val language = LanguageRepositoryImpl().getLanguage(this).ifEmpty { "vi" }
        val locale = Locale(language)
        Locale.setDefault(locale)
        val config = resources.configuration
        config.setLocale(locale)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocales(LocaleList(locale))
        }
        resources.updateConfiguration(config, resources.displayMetrics)

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            SaigonEyeCareAppTheme {
                MainScreen()
            }
        }
    }
}

