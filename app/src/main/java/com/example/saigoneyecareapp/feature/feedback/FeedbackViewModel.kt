package com.example.saigoneyecareapp.feature.feedback

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.domain.model.CreateFeedbackRequest
import com.example.saigoneyecareapp.domain.model.Feedback
import com.example.saigoneyecareapp.domain.repository.FeedbackRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FeedbackViewModel @Inject constructor(
    private val repository: FeedbackRepository
) : ViewModel() {

    private val _feedbackList = MutableStateFlow<List<Feedback>>(emptyList())
    val feedbackList: StateFlow<List<Feedback>> = _feedbackList

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        fetchFeedbacks()
    }

    fun fetchFeedbacks() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                _feedbackList.value = repository.getAllFeedback()
            } catch (e: Exception) {
                _errorMessage.value = "Lỗi khi tải đánh giá"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun submitFeedback(request: CreateFeedbackRequest) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val success = repository.submitFeedback(request)
            if (success) {
                fetchFeedbacks() // refresh danh sách
            } else {
                _errorMessage.value = "Gửi đánh giá thất bại"
            }
            _isLoading.value = false
        }
    }
}

