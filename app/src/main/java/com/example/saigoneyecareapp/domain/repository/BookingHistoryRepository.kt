package com.example.saigoneyecareapp.domain.repository

import com.example.saigoneyecareapp.domain.model.BookingHistoryItem

//Tách interface khỏi implementation.
//Giúp unit test dễ dàng, mock được.

interface BookingHistoryRepository {
    suspend fun getBookingHistory(): List<BookingHistoryItem>
}