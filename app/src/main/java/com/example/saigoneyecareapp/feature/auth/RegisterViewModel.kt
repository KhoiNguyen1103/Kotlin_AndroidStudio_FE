package com.example.saigoneyecareapp.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.domain.repository.UsersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val acceptedTerms: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val usersRepository: UsersRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState

    // update helpers
    private fun update(block: RegisterUiState.() -> RegisterUiState) {
        _uiState.value = _uiState.value.block()
    }

    fun onFullNameChange(v: String) = update { copy(fullName = v, errorMessage = null) }
    fun onEmailChange(v: String) = update { copy(email = v, errorMessage = null) }
    fun onPhoneChange(v: String) = update { copy(phone = v, errorMessage = null) }
    fun onPasswordChange(v: String) = update { copy(password = v, errorMessage = null) }
    fun onConfirmPasswordChange(v: String) = update { copy(confirmPassword = v, errorMessage = null) }
    fun onAcceptedTermsChange(v: Boolean) = update { copy(acceptedTerms = v, errorMessage = null) }

    fun registerUser() {
        val s = _uiState.value

        // VALIDATION
        when {
            s.fullName.isBlank() || s.email.isBlank() || s.phone.isBlank() ||
                    s.password.isBlank() || s.confirmPassword.isBlank() ->
                return update { copy(errorMessage = "Vui lòng điền đầy đủ thông tin") }

            !s.email.contains("@") ->
                return update { copy(errorMessage = "Email không hợp lệ") }

            s.password.length < 6 ->
                return update { copy(errorMessage = "Mật khẩu phải ít nhất 6 ký tự") }

            s.password != s.confirmPassword ->
                return update { copy(errorMessage = "Mật khẩu không khớp") }

            !s.acceptedTerms ->
                return update { copy(errorMessage = "Bạn phải đồng ý với điều khoản") }
        }

        update { copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            val res = usersRepository.register(
                fullName = s.fullName,
                email = s.email,
                phone = s.phone,
                password = s.password
            )

            if (res.isSuccess) {
                update { copy(isLoading = false, isSuccess = true) }
            } else {
                update {
                    copy(
                        isLoading = false,
                        errorMessage = res.exceptionOrNull()?.message ?: "Đăng ký thất bại"
                    )
                }
            }
        }
    }
}
