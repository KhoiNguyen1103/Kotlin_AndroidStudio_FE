package com.example.saigoneyecareapp.feature.booking

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.saigoneyecareapp.domain.model.BookingInfo

@Composable
fun BookingDetailScreen(
    navController: NavController,
    bookingInfo: BookingInfo
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.popBackStack() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF006241)
                )
            }
            Text(
                text = "Chi tiết lịch hẹn",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF006241)
            )
        }

        Text("Dịch vụ: ${bookingInfo.serviceName}", fontSize = 18.sp)
        Text("Chi nhánh: ${bookingInfo.branchName}", fontSize = 18.sp)
        Text("Ngày: ${bookingInfo.date}", fontSize = 18.sp)
        Text("Giờ: ${bookingInfo.time}", fontSize = 18.sp)
        Text("Tên khách: ${bookingInfo.customerName}", fontSize = 18.sp)
        Text("SĐT: ${bookingInfo.customerPhone}", fontSize = 18.sp)
        if (!bookingInfo.customerEmail.isNullOrEmpty()) {
            Text("Email: ${bookingInfo.customerEmail}", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { navController.popBackStack("home", inclusive = false) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006241))
        ) {
            Text("Quay về trang chủ", color = Color.White)
        }
    }
}
