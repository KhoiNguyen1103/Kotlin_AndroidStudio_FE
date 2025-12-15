package com.example.saigoneyecareapp.feature.news

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.domain.model.News
import com.example.saigoneyecareapp.domain.repository.NewsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsDetailViewModel @Inject constructor(
    private val newsRepository: NewsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Lấy newsId từ navigation argument
    private val newsId: String =
        savedStateHandle.get<String>("newsId")
            ?: throw IllegalArgumentException("newsId is missing")

    private val _news = MutableStateFlow<News?>(null)
    val news: StateFlow<News?> = _news.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadNewsDetail()
    }

    /** Load chi tiết tin tức dựa trên newsId */
    private fun loadNewsDetail() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            try {
                val newsDetail = newsRepository.getNewsById(newsId)
                if (newsDetail != null) {
                    _news.value = newsDetail
                } else {
                    _errorMessage.value = "Tin tức không tồn tại"
                }
            } catch (e: Exception) {
                _errorMessage.value = "Lỗi khi tải tin tức"
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
