package com.example.saigoneyecareapp.navigation

import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.saigoneyecareapp.domain.model.BookingInfo
import com.example.saigoneyecareapp.feature.auth.LoginScreen
import com.example.saigoneyecareapp.feature.auth.RegisterScreen
import com.example.saigoneyecareapp.feature.booking.BookingDetailScreen
import com.example.saigoneyecareapp.feature.booking.BookingScreen
import com.example.saigoneyecareapp.feature.booking.BookingViewModel
import com.example.saigoneyecareapp.feature.branches.BranchDetailScreen
import com.example.saigoneyecareapp.feature.branches.BranchesScreen
import com.example.saigoneyecareapp.feature.chat.ChatScreen
import com.example.saigoneyecareapp.feature.contact.ContactScreen
import com.example.saigoneyecareapp.feature.feedback.FeedbackScreen
import com.example.saigoneyecareapp.feature.history.BookingHistoryScreen
import com.example.saigoneyecareapp.feature.home.HomeScreen
import com.example.saigoneyecareapp.feature.news.NewsDetailScreen
import com.example.saigoneyecareapp.feature.news.NewsScreen
import com.example.saigoneyecareapp.feature.profile.ProfileScreen
import com.example.saigoneyecareapp.feature.profile.ProfileViewModel
import com.example.saigoneyecareapp.feature.service.ServiceScreen
import com.example.saigoneyecareapp.feature.services.ServiceDetailScreen
import kotlinx.serialization.json.Json

//AppNavGraph là nơi bạn khai báo tất cả các màn hình và đường dẫn (route)

@Composable
fun AppNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Destination.Home.route,
        modifier = modifier
    ) {

        // HOME
        composable(Destination.Home.route) {
            HomeScreen(navController)
        }

        // SERVICES
        composable(Destination.Services.route) {
            ServiceScreen(navController)
        }

        composable(Destination.ServiceDetail.route) { backStackEntry ->
            val serviceId = backStackEntry.arguments?.getString("serviceId") ?: ""
            ServiceDetailScreen(navController, serviceId)
        }

        // BRANCHES
        composable(Destination.Branches.route) {
            BranchesScreen(navController)
        }

        composable(Destination.BranchDetail.route) { backStackEntry ->
            val branchId = backStackEntry.arguments?.getString("branchId") ?: ""
            BranchDetailScreen(navController, branchId)
        }

        // BOOKING (1 route duy nhất)
        composable(
            route = Destination.Booking.route,
            arguments = listOf(
                navArgument("serviceId") { defaultValue = "" },
                navArgument("bookingJson") { defaultValue = "" }
            )
        ) { backStackEntry ->
            val serviceId = backStackEntry.arguments?.getString("serviceId") ?: ""
            val bookingJson = backStackEntry.arguments?.getString("bookingJson") ?: ""

            val bookingInfo = if (bookingJson.isNotEmpty()) {
                Json.decodeFromString<BookingInfo>(Uri.decode(bookingJson))
            } else null

            BookingScreen(
                navController = navController,
                serviceId = if (!serviceId.isNullOrEmpty()) serviceId else "",
                bookingInfo = bookingInfo
            )
        }

        // BOOKING DETAIL
        composable(Destination.BookingDetail.route) { backStackEntry ->
            val bookingJson = backStackEntry.arguments?.getString("bookingJson") ?: ""
            val bookingInfo =
                Json.decodeFromString<BookingInfo>(Uri.decode(bookingJson))

            BookingDetailScreen(navController, bookingInfo)
        }

        // HISTORY
        composable(Destination.History.route) {
            BookingHistoryScreen(navController)
        }

        // NEWS
        composable(Destination.News.route) {
            NewsScreen(navController)
        }

        composable(
            route = "newsDetail/{newsId}",
            arguments = listOf(navArgument("newsId") { type = NavType.StringType })
        ) {
            NewsDetailScreen(navController = navController)
        }

        // AUTH
        composable(Destination.Register.route) {
            RegisterScreen(navController)
        }

        composable(Destination.Login.route) {
            val profileViewModel = hiltViewModel<ProfileViewModel>()
            LoginScreen(navController = navController, profileViewModel = profileViewModel)
        }

        // PROFILE
        composable(Destination.Profile.route) {
            val vm = hiltViewModel<ProfileViewModel>()
            val user = vm.currentUser.value
            if (user != null) {
                ProfileScreen(
                    navController = navController,
                    user = user,
                    viewModel = vm,
                    onEdit = {},
                    onAppointments = { navController.navigate(Destination.History.route) },
                    onFeedback = { navController.navigate(Destination.Feedback.route) },
                    onSettings = {},
                    onLogout = {
                        vm.logout()
                        navController.navigate(Destination.Login.route) {
                            popUpTo(Destination.Home.route) { inclusive = false }
                        }
                    }
                )
            } else {
                CircularProgressIndicator(
                    modifier = Modifier.fillMaxSize().wrapContentSize()
                )
            }
        }

        // FEEDBACK
        composable(Destination.Feedback.route) {
            FeedbackScreen(navController)
        }

        // CONTACT
        composable(Destination.Contact.route) {
            ContactScreen(navController)
        }

        composable(Destination.Chat.route) {
            ChatScreen() // viewmodel sẽ được Hilt tự inject
        }
    }
}
