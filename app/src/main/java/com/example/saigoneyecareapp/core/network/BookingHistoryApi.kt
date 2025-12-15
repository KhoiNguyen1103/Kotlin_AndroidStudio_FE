package com.example.saigoneyecareapp.core.network

import com.example.saigoneyecareapp.domain.model.BookingHistoryItem
import retrofit2.http.GET

//Đây chính là API endpoint phía client Android.
//Khi gọi hàm này → Retrofit gửi request GET /booking-history lên server Ktor.

interface BookingHistoryApi {

    @GET("booking-history") // endpoint backend
    suspend fun getBookingHistory(): List<BookingHistoryItem>
}