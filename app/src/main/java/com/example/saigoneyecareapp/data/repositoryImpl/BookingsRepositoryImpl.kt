package com.example.saigoneyecareapp.data.repositoryImpl

import com.example.saigoneyecareapp.core.network.BookingsApi
import com.example.saigoneyecareapp.domain.model.Booking
import com.example.saigoneyecareapp.domain.model.CreateBookingRequest
import com.example.saigoneyecareapp.domain.repository.BookingsRepository
import javax.inject.Inject

class BookingsRepositoryImpl @Inject constructor(
    private val api: BookingsApi
) : BookingsRepository {

    override suspend fun getBookings(): List<Booking> {
        return try {
            api.getBookings()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getBookingById(id: String): Booking? {
        return try {
            api.getBooking(id)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun createBooking(request: CreateBookingRequest): Boolean {
        return try {
            api.createBooking(request)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
