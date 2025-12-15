package com.example.saigoneyecareapp.feature.auth

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.core.datastore.DataStoreManager
import com.example.saigoneyecareapp.core.network.LoginRequest
import com.example.saigoneyecareapp.core.network.UsersApi
import com.example.saigoneyecareapp.domain.model.Profile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val api: UsersApi,
    private val dataStoreManager: DataStoreManager // thêm DataStoreManager
) : ViewModel() {

    var email = mutableStateOf("")
    var password = mutableStateOf("")
    var passwordVisible = mutableStateOf(false)
    var errorMessage = mutableStateOf<String?>(null)
    var isLoading = mutableStateOf(false)

    val isLoginEnabled: Boolean
        get() = email.value.isNotBlank() && password.value.isNotBlank()

    fun login(onSuccess: (Profile) -> Unit) {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                val response = api.login(LoginRequest(email.value, password.value))
                if (response.isSuccessful) {
                    val body = response.body()!!
                    val profile = Profile(
                        id = body.id,
                        userId = body.id,
                        fullName = body.fullName,
                        email = body.email,
                        profileImageUrl = "https://i.pinimg.com/736x/6c/8b/b2/6c8bb241924e41a3e302446b2bcef724--om-minion.jpg",
                    )

//                     Lưu vào DataStore
                    dataStoreManager.saveUser(profile)

                    onSuccess(profile)
                } else {
                    errorMessage.value = "Email hoặc mật khẩu không đúng"
                }
            } catch (e: Exception) {
                errorMessage.value = e.message
            } finally {
                isLoading.value = false
            }
        }
    }
}
