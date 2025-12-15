package com.example.saigoneyecare.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.domain.model.Service
import com.example.saigoneyecareapp.domain.repository.ServicesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val servicesRepository: ServicesRepository
) : ViewModel() {

    // --- Banner ---
    private val _bannerImages = listOf(
        "https://thaiclinic.co/wp-content/uploads/2024/08/Phyathai-Nawamin-Hospital-3.png",
        "https://tse2.mm.bing.net/th/id/OIP.SXv74H5pnv68QMS4td8JYAHaE7?rs=1&pid=ImgDetMain&o=7&rm=3",
        "https://altalanodize.com/wp-content/uploads/2023/08/Shanghai-Commercial-Bank-2-1024x730.webp"
    )
    val bannerImages: List<String> get() = _bannerImages

    private val _currentBannerIndex = MutableStateFlow(0)
    val currentBannerIndex: StateFlow<Int> = _currentBannerIndex

    // --- Dịch vụ từ API ---
    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services

    // --- Hình ảnh cơ sở ---
    val facilityImages = listOf(
        "https://thumbs.dreamstime.com/b/bangkok-city-skyline-mahanakhon-skyscraper-tower-tallest-buildings-thailand-silom-area-thailand-79130173.jpg",
        "https://thumbs.dreamstime.com/b/tallest-building-bangkok-thailand-mahanakorn-tower-90585464.jpg",
        "https://as1.ftcdn.net/v2/jpg/02/61/29/40/1000_F_261294026_JmxJNoOL84fmX8j5a9UslTfJWGQvf3Dp.jpg",
        "https://storage1.thailand-real.estate/static/files/757c8w2/800-bangkok-downtown-thailand-financial-district-and-2022-12-16-04-35-05-utc.jpg"
    )

    init {
        startAutoSlide()
        fetchServices()
    }

    private fun startAutoSlide() {
        viewModelScope.launch {
            while (true) {
                delay(3000)
                val nextIndex = (_currentBannerIndex.value + 1) % _bannerImages.size
                _currentBannerIndex.value = nextIndex
            }
        }
    }

    private fun fetchServices() {
        viewModelScope.launch {
            try {
                _services.value = servicesRepository.getServices()
            } catch (e: Exception) {
                e.printStackTrace()
                _services.value = emptyList()
            }
        }
    }
}
