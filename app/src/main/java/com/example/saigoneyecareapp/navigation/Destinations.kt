package com.example.saigoneyecareapp.navigation

//sealed routes

sealed class Destination(val route: String) {

    object Home : Destination("home")

    object Services : Destination("services")
    object ServiceDetail : Destination("serviceDetail/{serviceId}") {
        fun createRoute(id: String) = "serviceDetail/$id"
    }

    object Branches : Destination("branches")
    object BranchDetail : Destination("branchDetail/{branchId}") {
        fun createRoute(id: String) = "branchDetail/$id"
    }

    object Booking : Destination("booking?serviceId={serviceId}&bookingJson={bookingJson}") {
        fun createRoute(serviceId: String? = null, bookingJson: String? = null): String {
            return buildString {
                append("booking?")
                append("serviceId=${serviceId ?: ""}")
                append("&bookingJson=${bookingJson ?: ""}")
            }
        }
    }

    object BookingDetail : Destination("bookingDetail/{bookingJson}") {
        fun createRoute(json: String) = "bookingDetail/$json"
    }

    object History : Destination("history")

    object News : Destination("news")
    object NewsDetail : Destination("newsDetail/{newsId}") {
        fun createRoute(id: String) = "newsDetail/$id"
    }

    object Contact : Destination("contact")
    object Feedback : Destination("feedback")
    object Profile : Destination("profile")

    object Login : Destination("login")
    object Register : Destination("register")

    object Chat : Destination("chat")
}