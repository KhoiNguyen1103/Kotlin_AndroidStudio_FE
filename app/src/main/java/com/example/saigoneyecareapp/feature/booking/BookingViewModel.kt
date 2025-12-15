package com.example.saigoneyecareapp.feature.booking

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.domain.model.BookingInfo
import com.example.saigoneyecareapp.domain.model.Branch
import com.example.saigoneyecareapp.domain.model.CreateBookingRequest
import com.example.saigoneyecareapp.domain.model.Service
import com.example.saigoneyecareapp.domain.repository.BookingsRepository
import com.example.saigoneyecareapp.domain.repository.BranchesRepository
import com.example.saigoneyecareapp.domain.repository.ServicesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val bookingsRepository: BookingsRepository,
    private val servicesRepository: ServicesRepository,
    private val branchesRepository: BranchesRepository
) : ViewModel() {

    // --- State danh sách services ---
    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services

    // --- State danh sách branches ---
    private val _branches = MutableStateFlow<List<Branch>>(emptyList())
    val branches: StateFlow<List<Branch>> = _branches

    // --- Booking hiện tại (để hiển thị chi tiết sau khi tạo) ---
    val currentBooking = MutableStateFlow<BookingInfo?>(null)

    // Load services từ API
    fun loadServices() {
        viewModelScope.launch {
            val list = servicesRepository.getServices()
            Log.d("BookingViewModel", "Services: $list")
            _services.value = list
        }
    }

    // Load branches từ API
    fun loadBranches() {
        viewModelScope.launch {
            val list = branchesRepository.getBranches()
            Log.d("BookingViewModel", "Branches: $list")
            _branches.value = list
        }
    }

    // Tạo booking mới
    fun createBooking(
        serviceId: String,
        branchId: String,
        date: String,
        time: String,
        name: String,
        phone: String,
        email: String?,
        isEmailConfirmed: Boolean,
        onResult: (success: Boolean, bookingInfo: BookingInfo?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val request = CreateBookingRequest(
                    serviceId = serviceId,
                    branchId = branchId,
                    date = date,
                    time = time,
                    customerName = name,
                    customerPhone = phone,
                    customerEmail = email ?: "",
                )

                val success = bookingsRepository.createBooking(request)

                // Log chi tiết backend
                Log.d("BookingViewModel", "CreateBooking Request: $request, Success: $success")

                if (success) {
                    val serviceName = services.value.firstOrNull { it.id == serviceId }?.name ?: ""
                    val branchName = branches.value.firstOrNull { it.id == branchId }?.name ?: ""
                    val bookingInfo = BookingInfo(
                        serviceId = serviceId,
                        serviceName = serviceName,
                        branchId = branchId,
                        branchName = branchName,
                        date = date,
                        time = time,
                        customerName = name,
                        customerPhone = phone,
                        customerEmail = email,
                    )

                    currentBooking.value = bookingInfo
                    onResult(true, bookingInfo)
                } else {
                    onResult(false, null)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false, null)
            }
        }
    }
}