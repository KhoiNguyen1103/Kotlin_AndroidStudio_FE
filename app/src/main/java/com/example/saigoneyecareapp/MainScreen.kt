package com.example.saigoneyecareapp

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Reviews
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.saigoneyecareapp.navigation.AppNavGraph

@Composable
fun MainScreen() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController = navController)
        }
    ) { innerPadding ->
        // Dùng AppNavGraph duy nhất, tất cả routes đều ở đây
        AppNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
@Composable
fun BottomNavigationBar(navController: NavHostController) {
    val items = listOf(
        BottomNavItem(R.string.home_title, "home", Icons.Default.Home),
        BottomNavItem(R.string.featured_services, "services", Icons.Default.MedicalServices),
//        BottomNavItem(R.string.book_appointment, "booking", Icons.Default.DateRange),
//        BottomNavItem(R.string.news_title, "news", Icons.AutoMirrored.Filled.Article),
        BottomNavItem(R.string.branches, "branches", Icons.Default.LocationOn),
        BottomNavItem(R.string.feedback_title, "feedback", Icons.Default.Reviews),
//        BottomNavItem(R.string.profile, "profile", Icons.Default.Person) // <-- thêm đây
//        BottomNavItem(R.string.contact, "contact", Icons.Default.Person)
    )

    NavigationBar(containerColor = Color.White) {
        val currentDestination = navController.currentBackStackEntryAsState().value?.destination

        items.forEach { item ->
            val selected = currentDestination?.route == item.route
            val labelText = stringResource(id = item.labelResId) // <-- lấy stringResource

            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id)
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = labelText,
                        tint = if (selected) Color(0xFF006241) else Color.Gray
                    )
                },
                label = {
                    Text(labelText, color = if (selected) Color(0xFF006241) else Color.Gray)
                }
            )
        }
    }
}
data class BottomNavItem(
    val labelResId: Int,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

