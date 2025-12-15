package com.example.saigoneyecareapp.feature.services

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.core.network.ServicesApi
import com.example.saigoneyecareapp.domain.model.Service
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ServiceDetailViewModel @Inject constructor(
    private val servicesApi: ServicesApi
) : ViewModel() {

    private val _service = MutableStateFlow<Service?>(null)
    val service: StateFlow<Service?> = _service

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun fetchServiceDetail(serviceId: String) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val detail = servicesApi.getService(serviceId)
                _service.value = detail
            } catch (e: Exception) {
                e.printStackTrace()      // Thêm log này để biết lỗi
                _service.value = null
            } finally {
                _isLoading.value = false
            }
        }
    }
}
