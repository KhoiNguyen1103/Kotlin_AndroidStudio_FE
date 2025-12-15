package com.example.saigoneyecareapp.feature.booking

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.saigoneyecareapp.domain.model.BookingInfo
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.*

//UI (Compose)
//↓  (gọi)
//ViewModel (BookingViewModel)
//↓   (gọi)
//Repository (BookingRepositoryImpl)
//↓   (gọi)
//Retrofit API (BookingApi)
//↓   (HTTP request)
//Backend (Ktor + PostgreSQL

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    navController: NavController,
    bookingInfo: BookingInfo? = null,
    serviceId: String = "",
    bookingViewModel: BookingViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Load services và branches khi screen composition
    LaunchedEffect(Unit) {
        if (bookingViewModel.services.value.isEmpty()) bookingViewModel.loadServices()
        if (bookingViewModel.branches.value.isEmpty()) bookingViewModel.loadBranches()
    }

    val services by bookingViewModel.services.collectAsState()
    val branches by bookingViewModel.branches.collectAsState()

    // --- Form state ---
    var selectedService by remember { mutableStateOf("") }
    var selectedBranch by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf(TextFieldValue("")) }
    var customerPhone by remember { mutableStateOf(TextFieldValue("")) }
    var customerEmail by remember { mutableStateOf(TextFieldValue("")) }
    var isEmailConfirmed by remember { mutableStateOf(false) }

    // Cập nhật giá trị mặc định khi load services/branches xong
    LaunchedEffect(services) {
        if (services.isNotEmpty() && selectedService.isEmpty()) {
            val defaultService = services.find { it.id == serviceId } ?: services.first()
            selectedService = defaultService.name
        }
    }

    LaunchedEffect(branches) {
        if (branches.isNotEmpty() && selectedBranch.isEmpty()) {
            selectedBranch = branches.first().name
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- Header ---
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFF006241)
                    )
                }
                Text(
                    text = "Đặt lịch khám",
                    fontSize = 24.sp,
                    color = Color(0xFF006241),
                    fontWeight = FontWeight.Bold
                )
            }

            // --- Dịch vụ ---
            var expandedService by remember { mutableStateOf(false) }
            val serviceNames = services.map { it.name }
            ExposedDropdownMenuBox(
                expanded = expandedService,
                onExpandedChange = { expandedService = !expandedService }
            ) {
                OutlinedTextField(
                    value = selectedService,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Dịch vụ") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedService) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedService,
                    onDismissRequest = { expandedService = false }
                ) {
                    serviceNames.forEach { name ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                selectedService = name
                                expandedService = false
                            }
                        )
                    }
                }
            }

            // --- Chi nhánh ---
            var expandedBranch by remember { mutableStateOf(false) }
            val branchNames = branches.map { it.name }
            ExposedDropdownMenuBox(
                expanded = expandedBranch,
                onExpandedChange = { expandedBranch = !expandedBranch }
            ) {
                OutlinedTextField(
                    value = selectedBranch,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Chi nhánh") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedBranch) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedBranch,
                    onDismissRequest = { expandedBranch = false }
                ) {
                    branchNames.forEach { name ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                selectedBranch = name
                                expandedBranch = false
                            }
                        )
                    }
                }
            }

            // --- Ngày ---
            DatePickerField(value = selectedDate, onValueChange = { selectedDate = it })

            // --- Giờ ---
            TimePickerField(value = selectedTime, onValueChange = { selectedTime = it })

            // --- Thông tin khách hàng ---
            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Họ và tên") },
                trailingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = customerPhone,
                onValueChange = { customerPhone = it },
                label = { Text("Số điện thoại") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = customerEmail,
                onValueChange = { customerEmail = it },
                label = { Text("Email (tùy chọn)") },
                modifier = Modifier.fillMaxWidth()
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = isEmailConfirmed,
                    onCheckedChange = { isEmailConfirmed = it }
                )
                Text("Xác nhận gửi email/SMS")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (selectedService.isNotEmpty() && selectedBranch.isNotEmpty()
                        && selectedDate.isNotEmpty() && selectedTime.isNotEmpty()
                        && customerName.text.isNotBlank() && customerPhone.text.isNotBlank()
                    ) {
                        val selectedServiceId = services.first { it.name == selectedService }.id
                        val selectedBranchId = branches.first { it.name == selectedBranch }.id
                        val email = customerEmail.text.ifBlank { null }

                        bookingViewModel.createBooking(
                            serviceId = selectedServiceId,
                            branchId = selectedBranchId,
                            date = selectedDate,
                            time = selectedTime,
                            name = customerName.text,
                            phone = customerPhone.text,
                            email = email,
                            isEmailConfirmed = isEmailConfirmed
                        ) { success, bookingInfoCreated ->
                            if (success && bookingInfoCreated != null) {
                                // Lưu booking mới vào ViewModel
                                bookingViewModel.currentBooking.value = bookingInfoCreated
                                // Chuyển sang màn hình chi tiết
                                val bookingJson = Uri.encode(Json.encodeToString(bookingInfoCreated))
                                navController.navigate("bookingDetail/$bookingJson") {
                                    launchSingleTop = true
                                }
                            } else {
                                Toast.makeText(context, "Đặt lịch thất bại!", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } else {
                        Toast.makeText(context, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF006241)),
                enabled = isEmailConfirmed
            ) {
                Text("Đặt lịch", color = Color.White)
            }
        }
    }
}


@Composable
fun DatePickerField(
    value: String,
    onValueChange: (String) -> Unit
) {
    val context = LocalContext.current
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text("Ngày") },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = null,
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        val calendar = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                onValueChange("%04d-%02d-%02d".format(year, month + 1, day))
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                )
            },
            textStyle = LocalTextStyle.current.copy(color = if (value.isEmpty()) Color.Gray else Color.Black),
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    val calendar = Calendar.getInstance()
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            onValueChange("%04d-%02d-%02d".format(year, month + 1, day))
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    ).show()
                }
        )
    }
}

@Composable
fun TimePickerField(
    value: String,
    onValueChange: (String) -> Unit
) {
    val context = LocalContext.current
    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        label = { Text("Giờ") },
        trailingIcon = {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = null,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    val calendar = Calendar.getInstance()
                    TimePickerDialog(
                        context,
                        { _, hour, minute ->
                            onValueChange("%02d:%02d".format(hour, minute))
                        },
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE),
                        true
                    ).show()
                }
            )
        },
        textStyle = LocalTextStyle.current.copy(color = if (value.isEmpty()) Color.Gray else Color.Black),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                val calendar = Calendar.getInstance()
                TimePickerDialog(
                    context,
                    { _, hour, minute ->
                        onValueChange("%02d:%02d".format(hour, minute))
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            }
    )
}
