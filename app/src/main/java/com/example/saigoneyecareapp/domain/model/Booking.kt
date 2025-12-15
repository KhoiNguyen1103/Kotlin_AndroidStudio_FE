package com.example.saigoneyecareapp.domain.model
import kotlinx.serialization.Serializable
//Dùng để trao đổi giữa ViewModel Repository UI.
data class Booking(
    val id: String,                // UUID từ server
    val serviceId: String,
    val branchId: String,
    val date: String,              // yyyy-MM-dd
    val time: String,              // HH:mm
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String?,
    val isEmailConfirmed: Boolean
)

data class CreateBookingRequest(
    val serviceId: String,
    val branchId: String,
    val date: String,
    val time: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String? = null,
    val isEmailConfirmed: Boolean = false
)

data class BookingResponse(
    val id: String,
    val serviceId: String,
    val branchId: String,
    val date: String,
    val time: String,
    val customerName: String,
    val customerPhone: String,
    val customerEmail: String?,
    val isEmailConfirmed: Boolean
)

//Được Retrofit map từ JSON backend thành Kotlin object.
data class BookingHistoryItem(
    val id: String,
    val serviceName: String,
    val branchName: String,
    val date: String,
    val time: String,
    val status: String
)
@Serializable
data class BookingInfo(
    val serviceId: String = "",
    val serviceName: String = "",
    val branchId: String = "",     // thêm branchId
    val branchName: String = "",
    val date: String = "",
    val time: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val customerEmail: String? = ""
)