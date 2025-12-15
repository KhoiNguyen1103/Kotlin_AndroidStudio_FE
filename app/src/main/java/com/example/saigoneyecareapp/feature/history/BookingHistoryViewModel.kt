package com.example.saigoneyecareapp.feature.history

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.saigoneyecareapp.domain.model.BookingHistoryItem
import com.example.saigoneyecareapp.domain.repository.BookingHistoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookingHistoryViewModel @Inject constructor(
    private val repo: BookingHistoryRepository
) : ViewModel() {

    // Danh sách lịch sử
    private val _bookingHistory = mutableStateListOf<BookingHistoryItem>()
    val bookingHistory: List<BookingHistoryItem> get() = _bookingHistory

    // Trạng thái loading
    val isLoading = mutableStateOf(false)

    // Trạng thái lỗi (nếu cần hiển thị Snackbar)
    val errorMessage = mutableStateOf<String?>(null)

    fun fetchBookingHistory() {
        viewModelScope.launch {
            try {
                isLoading.value = true
                errorMessage.value = null

                val result = repo.getBookingHistory()

                _bookingHistory.clear()
                _bookingHistory.addAll(result)

            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Đã xảy ra lỗi khi tải lịch sử"
            } finally {
                isLoading.value = false
            }
        }
    }
}
