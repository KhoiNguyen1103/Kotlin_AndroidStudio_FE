package com.example.saigoneyecareapp.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.saigoneyecareapp.domain.model.Profile
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore("user_prefs")

//DataStore dùng để lưu local
@Singleton
class DataStoreManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val gson = Gson()
    private val USER_KEY = stringPreferencesKey("user")

    // Lưu profile sau khi đăng nhập.
    suspend fun saveUser(profile: Profile) {
        context.dataStore.edit { prefs ->
            prefs[USER_KEY] = gson.toJson(profile)
        }
    }

    // Tự động đăng nhập lần sau.
    suspend fun getUserFromStorage(): Profile? {
        val prefs = context.dataStore.data.first()
        val json = prefs[USER_KEY] ?: return null
        return gson.fromJson(json, Profile::class.java)
    }

    // Xóa user khi logout.
    suspend fun clearUser() {
        context.dataStore.edit { prefs ->
            prefs.remove(USER_KEY)
        }
    }
}