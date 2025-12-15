package com.example.saigoneyecareapp.core.network

import com.example.saigoneyecareapp.domain.model.Booking
import com.example.saigoneyecareapp.domain.model.BookingResponse
import com.example.saigoneyecareapp.domain.model.CreateBookingRequest
import retrofit2.Response       // <-- Sửa lại ở đây
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface BookingsApi {

    // Lấy danh sách tất cả booking
    @GET("bookings")
    suspend fun getBookings(): List<Booking>

    // Lấy chi tiết booking theo ID
    @GET("bookings/{id}")
    suspend fun getBooking(@Path("id") id: String): Booking

    // Tạo booking mới
    @POST("bookings")
    suspend fun createBooking(@Body booking: CreateBookingRequest)
}