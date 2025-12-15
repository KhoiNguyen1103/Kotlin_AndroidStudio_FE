package com.example.saigoneyecareapp.feature.contact

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.domain.model.CreateContactRequest
import com.example.saigoneyecareapp.domain.repository.ContactRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val contactRepository: ContactRepository
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name.asStateFlow()

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _message = MutableStateFlow("")
    val message: StateFlow<String> = _message.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _isSuccess = MutableStateFlow(false)
    val isSuccess: StateFlow<Boolean> = _isSuccess.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // ----------------------------
    // Cập nhật dữ liệu người dùng nhập
    // ----------------------------
    fun updateName(newName: String) { _name.value = newName }
    fun updateEmail(newEmail: String) { _email.value = newEmail }
    fun updateMessage(newMessage: String) { _message.value = newMessage }

    // ----------------------------
    // Gửi form liên hệ
    // ----------------------------
    fun submitForm() {
        val currentName = _name.value.trim()
        val currentEmail = _email.value.trim()
        val currentMessage = _message.value.trim()

        if (currentName.isEmpty() || currentEmail.isEmpty() || currentMessage.isEmpty()) {
            _errorMessage.value = "Vui lòng nhập đầy đủ thông tin."
            return
        }

        if (!isValidEmail(currentEmail)) {
            _errorMessage.value = "Email không hợp lệ."
            return
        }

        viewModelScope.launch {
            _isSubmitting.value = true
            _errorMessage.value = null
            _isSuccess.value = false

            try {
                val request = CreateContactRequest(
                    name = currentName,
                    email = currentEmail,
                    message = currentMessage
                )

                val success = contactRepository.createContact(request)

                if (success) {
                    _isSuccess.value = true
                    resetForm()
                } else {
                    _errorMessage.value = "Gửi liên hệ thất bại"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Lỗi kết nối: ${e.message}"
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    // ----------------------------
    // Reset form sau khi gửi thành công
    // ----------------------------
    fun resetForm() {
        _name.value = ""
        _email.value = ""
        _message.value = ""
    }

    // ----------------------------
    // Kiểm tra định dạng email hợp lệ
    // ----------------------------
    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}
