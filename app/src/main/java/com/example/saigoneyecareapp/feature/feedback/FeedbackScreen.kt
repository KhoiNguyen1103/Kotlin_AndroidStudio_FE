package com.example.saigoneyecareapp.feature.feedback

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.saigoneyecareapp.domain.model.CreateFeedbackRequest
import com.example.saigoneyecareapp.domain.model.Feedback
import com.example.saigoneyecareapp.domain.model.Service
import com.example.saigoneyecareapp.feature.profile.ProfileViewModel
import com.example.saigoneyecareapp.feature.services.ServiceViewModel

private val BrandGreen = Color(0xFF006241)
private val CardBg = Color(0xFFF5F5F5)
private val StarYellow = Color(0xFFFFB300)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedbackScreen(
    navController: NavController,
    feedbackViewModel: FeedbackViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel(),
    serviceViewModel: ServiceViewModel = hiltViewModel()
) {
    val passedProfile = navController.previousBackStackEntry
        ?.savedStateHandle
        ?.get<com.example.saigoneyecareapp.domain.model.Profile>("profile")

    LaunchedEffect(passedProfile) {
        passedProfile?.let { profileViewModel.setUser(it) }
    }

    val currentUser = profileViewModel.currentUser.value
    val feedbackList by feedbackViewModel.feedbackList.collectAsState()
    val isLoadingFeedback by feedbackViewModel.isLoading.collectAsState()
    val services by serviceViewModel.services.collectAsState(initial = emptyList())
    val isLoadingServices by serviceViewModel.isLoading.collectAsState()
    var showSubmitForm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Đánh giá", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BrandGreen,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showSubmitForm = true },
                containerColor = BrandGreen,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) { Icon(Icons.Default.Add, contentDescription = null) }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {

            if (isLoadingFeedback) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = BrandGreen)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    // Header Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = BrandGreen),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = StarYellow,
                                    modifier = Modifier.size(50.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Đánh giá dịch vụ",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    "Xem và gửi đánh giá cho các dịch vụ tại phòng khám",
                                    fontSize = 14.sp,
                                    color = Color.White.copy(alpha = 0.85f),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }

                    // Feedback count
                    item {
                        Text(
                            "Số đánh giá (${feedbackList.size})",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = BrandGreen,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }

                    // Empty state
                    if (feedbackList.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Chưa có đánh giá nào", color = Color.Gray)
                            }
                        }
                    } else {
                        items(feedbackList) { feedback ->
                            FeedbackItemModern(feedback)
                        }
                    }
                }
            }

            if (showSubmitForm) {
                SubmitFeedbackDialogModern(
                    feedbackViewModel = feedbackViewModel,
                    userId = currentUser?.userId ?: "",
                    userName = currentUser?.fullName ?: "",
                    services = services,
                    onDismiss = { showSubmitForm = false },
                    isLoadingServices = isLoadingServices
                )
            }
        }
    }
}

@Composable
fun FeedbackItemModern(feedback: Feedback) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9))
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = BrandGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(feedback.userName, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.DarkGray)
                        Text(feedback.createdDate, fontSize = 12.sp, color = Color.Gray)
                    }
                }
                RatingStars(feedback.rating)
            }

            Spacer(modifier = Modifier.height(10.dp))

            feedback.serviceName?.let {
                Surface(
                    color = BrandGreen.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(it, color = BrandGreen, fontSize = 12.sp, modifier = Modifier.padding(6.dp))
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            Text(feedback.content, fontSize = 14.sp, color = Color.DarkGray, lineHeight = 20.sp)

            feedback.adminReply?.let { reply ->
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = Color(0xFFE8F5E9),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Phản hồi từ admin", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = BrandGreen)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(reply, fontSize = 13.sp, color = Color.DarkGray)
                    }
                }
            }
        }
    }
}

@Composable
fun RatingStars(rating: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        repeat(5) { index ->
            Icon(
                Icons.Default.Star,
                contentDescription = null,
                tint = if (index < rating) StarYellow else Color.LightGray,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubmitFeedbackDialogModern(
    feedbackViewModel: FeedbackViewModel,
    userId: String,
    userName: String,
    services: List<Service>,
    onDismiss: () -> Unit,
    isLoadingServices: Boolean
) {
    var content by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf(0) }
    var expandedService by remember { mutableStateOf(false) }
    var selectedServiceName by remember { mutableStateOf("") }

    LaunchedEffect(isLoadingServices) {
        if (!isLoadingServices && services.isNotEmpty()) {
            selectedServiceName = services.first().name
        }
    }

    val selectedServiceId = services.find { it.name == selectedServiceName }?.id ?: ""

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gửi đánh giá", fontWeight = FontWeight.Bold, color = BrandGreen) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isLoadingServices) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrandGreen)
                    }
                } else {
                    ExposedDropdownMenuBox(
                        expanded = expandedService,
                        onExpandedChange = { expandedService = !expandedService }
                    ) {
                        OutlinedTextField(
                            value = selectedServiceName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Chọn dịch vụ") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedService) },
                            modifier = Modifier.fillMaxWidth().menuAnchor()
                        )
                        ExposedDropdownMenu(
                            expanded = expandedService,
                            onDismissRequest = { expandedService = false }
                        ) {
                            services.forEach { service ->
                                DropdownMenuItem(
                                    text = { Text(service.name) },
                                    onClick = {
                                        selectedServiceName = service.name
                                        expandedService = false
                                    }
                                )
                            }
                        }
                    }

                    Text("Đánh giá")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(5) { index ->
                            IconButton(onClick = { rating = index + 1 }) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = null,
                                    tint = if (index < rating) StarYellow else Color.LightGray
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Nội dung đánh giá") },
                        modifier = Modifier.fillMaxWidth().height(150.dp),
                        maxLines = 6
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val request = CreateFeedbackRequest(
                        userId = userId,
                        serviceId = selectedServiceId,
                        rating = rating,
                        content = content
                    )
                    feedbackViewModel.submitFeedback(request)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrandGreen)
            ) {
                Text("Gửi", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Hủy", color = BrandGreen) }
        }
    )
}