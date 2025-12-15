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
class ServiceViewModel @Inject constructor(
    private val servicesApi: ServicesApi
) : ViewModel() {

    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        fetchServices()
    }

    private fun fetchServices() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val list = servicesApi.getServices()
                _services.value = list
            } catch (e: Exception) {
                e.printStackTrace()
                _services.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }
}
