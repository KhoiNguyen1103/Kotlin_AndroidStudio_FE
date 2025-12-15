package com.example.saigoneyecareapp.data.repositoryImpl

import com.example.saigoneyecareapp.core.network.BookingHistoryApi
import com.example.saigoneyecareapp.domain.model.BookingHistoryItem
import com.example.saigoneyecareapp.domain.repository.BookingHistoryRepository
import javax.inject.Inject

//Repository gọi API → trả dữ liệu cho ViewModel.
//Tách biệt logic data khỏi UI → đúng chuẩn MVVM + Clean Architecture.

class BookingHistoryRepositoryImpl @Inject constructor(
    private val api: BookingHistoryApi
) : BookingHistoryRepository {

    override suspend fun getBookingHistory(): List<BookingHistoryItem> {
        return api.getBookingHistory()
    }
}
