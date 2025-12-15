package com.example.saigoneyecareapp.feature.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.saigoneyecareapp.domain.model.BookingHistoryItem

private val BrandGreen = Color(0xFF006241)
private val CardBg = Color(0xFFF9F9F9)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingHistoryScreen(
    navController: NavController,
    viewModel: BookingHistoryViewModel = hiltViewModel()
) {
    val history = viewModel.bookingHistory
    val isLoading by viewModel.isLoading

    LaunchedEffect(Unit) {
        viewModel.fetchBookingHistory()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Lịch sử đặt lịch",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BrandGreen),
                modifier = Modifier.shadow(6.dp)
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.White)
        ) {
            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        CircularProgressIndicator(color = BrandGreen)
                    }
                }

                history.isEmpty() -> {
                    EmptyBookingHistory()
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(history) { item ->
                            BookingHistoryCard(item)
                        }
                    }
                }
            }
        }
    }
}

// ====================== CARD ITEM ======================

@Composable
fun BookingHistoryCard(item: BookingHistoryItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, shape = MaterialTheme.shapes.medium),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Service name
            Text(
                text = item.serviceName,
                fontSize = 18.sp,
                color = BrandGreen,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(8.dp))

            BookingInfoRow(
                icon = Icons.Default.LocationOn,
                label = "Chi nhánh",
                value = item.branchName
            )
            BookingInfoRow(
                icon = Icons.Default.DateRange,
                label = "Ngày",
                value = item.date
            )
            BookingInfoRow(
                icon = Icons.Default.AccessTime,
                label = "Giờ",
                value = item.time
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}


// ====================== ROW INFO ======================

@Composable
fun BookingInfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
        Icon(icon, contentDescription = null, tint = BrandGreen, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text("$label: ", fontWeight = FontWeight.Medium, color = Color.DarkGray)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
}

// ====================== EMPTY STATE ======================

@Composable
fun EmptyBookingHistory() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Default.EventBusy,
            contentDescription = null,
            tint = Color.Gray,
            modifier = Modifier.size(80.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("Bạn chưa có lịch sử đặt lịch", fontSize = 18.sp, color = Color.Gray)
    }
}
