package com.example.saigoneyecareapp.feature.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.domain.model.News
import com.example.saigoneyecareapp.domain.model.NewsCategory
import com.example.saigoneyecareapp.domain.repository.NewsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(
    private val newsRepository: NewsRepository
) : ViewModel() {

    private val _allNews = MutableStateFlow<List<News>>(emptyList())
    private val _newsList = MutableStateFlow<List<News>>(emptyList())
    val newsList: StateFlow<List<News>> = _newsList.asStateFlow()

    private val _featuredNews = MutableStateFlow<List<News>>(emptyList())
    val featuredNews: StateFlow<List<News>> = _featuredNews.asStateFlow()

    private val _categories = MutableStateFlow<List<NewsCategory>>(emptyList())
    val categories: StateFlow<List<NewsCategory>> = _categories.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadCategories()
        loadAllNews()
        loadFeaturedNews()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                _categories.value = newsRepository.getCategories()
            } catch (e: Exception) {
                _errorMessage.value = "Không tải được danh mục"
            }
        }
    }

    private fun loadAllNews() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val all = newsRepository.getAllNews()
                _allNews.value = all
                _newsList.value = all
            } catch (e: Exception) {
                _newsList.value = emptyList()
                _errorMessage.value = "Không tải được tin tức"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun loadFeaturedNews() {
        viewModelScope.launch {
            try {
                _featuredNews.value = newsRepository.getFeatureNews()
            } catch (e: Exception) {
                _errorMessage.value = "Không tải được tin nổi bật"
            }
        }
    }

    fun selectCategory(categoryId: String?) {
        _selectedCategory.value = categoryId
        filterNews()
    }

    fun searchNews(query: String) {
        _searchQuery.value = query
        filterNews()
    }

    private fun filterNews() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                var filtered = _allNews.value

                _selectedCategory.value?.let { selected ->
                    filtered = filtered.filter { it.categoryId == selected }
                }

                val query = _searchQuery.value
                if (query.isNotBlank()) {
                    filtered = filtered.filter {
                        it.title?.contains(query, ignoreCase = true) == true ||
                                it.shortDescription?.contains(query, ignoreCase = true) == true
                    }
                }

                _newsList.value = filtered

            } catch (e: Exception) {
                _newsList.value = emptyList()
                _errorMessage.value = "Không tải được tin tức"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
