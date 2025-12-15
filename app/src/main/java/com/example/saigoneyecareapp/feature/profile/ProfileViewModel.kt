package com.example.saigoneyecareapp.feature.profile

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.core.datastore.DataStoreManager
import com.example.saigoneyecareapp.core.network.ProfileApi
import com.example.saigoneyecareapp.core.network.ProfileResponse
import com.example.saigoneyecareapp.domain.model.Profile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileApi: ProfileApi,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {

    // User hiện tại (Compose sẽ observe)
    val currentUser = mutableStateOf<Profile?>(null)

    // Trạng thái loading / error
    val isLoading = mutableStateOf(false)
    val errorMessage = mutableStateOf<String?>(null)

    init {
        // Load user từ DataStore khi ViewModel khởi tạo
        loadUserFromStorage()
    }

    /** Load user đã lưu từ DataStore */
    fun loadUserFromStorage() {
        viewModelScope.launch {
            val saved = dataStoreManager.getUserFromStorage()
            currentUser.value = saved
        }
    }

    /** Thiết lập user hiện tại (in-memory + DataStore) */
    fun setUser(profile: Profile) {
        currentUser.value = profile
        viewModelScope.launch {
            dataStoreManager.saveUser(profile)
        }
    }

    /** Xóa user — logout */
    fun clearUser() {
        currentUser.value = null
        viewModelScope.launch {
            dataStoreManager.clearUser()
        }
    }

    /** Gọi API để fetch profile chi tiết từ server */
    fun loadProfile(profileId: String) {
        viewModelScope.launch {
            isLoading.value = true
            try {
                val response = profileApi.getProfile(profileId)
                if (response.isSuccessful) {
                    val profile = response.body()?.toProfile()
                    if (profile != null) {
                        setUser(profile)
                    } else {
                        errorMessage.value = "Không thể parse profile"
                    }
                } else {
                    errorMessage.value = "Không tìm thấy profile"
                }
            } catch (e: Exception) {
                errorMessage.value = e.localizedMessage ?: "Lỗi không xác định"
            } finally {
                isLoading.value = false
            }
        }
    }

    /** Logout tiện lợi cho UI */
    fun logout() {
        clearUser()
    }

    /** Mapper từ API response sang domain model */
    private fun ProfileResponse.toProfile(): Profile {
        return Profile(
            id = id,
            userId = userId,
            fullName = fullName,
            email = email,
            profileImageUrl = profileImageUrl
                ?: "https://i.pinimg.com/736x/6c/8b/b2/6c8bb241924e41a3e302446b2bcef724--om-minion.jpg"
        )
    }
}
