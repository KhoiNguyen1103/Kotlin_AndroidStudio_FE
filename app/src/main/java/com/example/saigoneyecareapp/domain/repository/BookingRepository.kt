package com.example.saigoneyecareapp.domain.repository

import com.example.saigoneyecareapp.domain.model.Booking
import com.example.saigoneyecareapp.domain.model.CreateBookingRequest

interface BookingsRepository {
    suspend fun getBookings(): List<Booking>
    suspend fun getBookingById(id: String): Booking?
    suspend fun createBooking(request: CreateBookingRequest): Boolean
}
