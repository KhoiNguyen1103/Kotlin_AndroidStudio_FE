package com.example.saigoneyecareapp.feature.branches

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BranchDetailScreen(
    navController: NavController,
    branchId: String,
    viewModel: BranchDetailViewModel = hiltViewModel()
) {
    val branch by viewModel.branch.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(branchId) {
        viewModel.loadBranch(branchId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chi tiết chi nhánh", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Quay lại",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF006241),
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        branch?.let { b ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(b.imageUrl),
                    contentDescription = b.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentScale = ContentScale.Crop
                )

                Text(b.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(b.description)
                Text(b.description)

                InfoRow(icon = Icons.Default.LocationOn, label = "Địa chỉ", value = b.address)
                InfoRow(icon = Icons.Default.Phone, label = "Điện thoại", value = b.phone)
                InfoRow(icon = Icons.Default.Email, label = "Email", value = b.email)
                Text("Giờ làm việc: ${b.hours}", style = MaterialTheme.typography.bodyMedium)

                Button(
                    onClick = {
                        val gmmIntentUri = Uri.parse("geo:${b.latitude},${b.longitude}?q=${b.name}")
                        val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                        mapIntent.setPackage("com.google.android.apps.maps")
                        try {
                            context.startActivity(mapIntent)
                        } catch (e: Exception) {
                            Toast.makeText(context, "Không thể mở Google Maps", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF34A853))
                ) {
                    Text("Xem trên bản đồ", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        } ?: run {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF006241))
            }
        }
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Icon(icon, contentDescription = label, tint = Color(0xFF006241))
        Column {
            Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(value)
        }
    }
}
