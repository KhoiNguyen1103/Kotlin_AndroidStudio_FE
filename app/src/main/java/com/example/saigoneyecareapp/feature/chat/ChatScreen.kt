package com.example.saigoneyecareapp.feature.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.saigoneyecareapp.feature.booking.BookingViewModel
import com.example.saigoneyecareapp.utils.AIMessage  // 🔹 Nhớ import đúng AIMessage
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.items

@Composable
fun ChatScreen(
    bookingViewModel: BookingViewModel = hiltViewModel(),
    chatViewModel: ChatViewModel = hiltViewModel()
) {
    val messages by chatViewModel.messages.collectAsState(initial = emptyList<AIMessage>())
    val pendingArgs by chatViewModel.pendingBookingArgs.collectAsState(initial = null)
    val services by bookingViewModel.services.collectAsState(initial = emptyList())
    val branches by bookingViewModel.branches.collectAsState(initial = emptyList())
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }

    // Load services/branches once when screen is entered
    LaunchedEffect(Unit) {
        bookingViewModel.loadServices()
        bookingViewModel.loadBranches()
    }

    // When pending args appear and services/branches are loaded, try auto-confirm the booking
    LaunchedEffect(pendingArgs, services.size, branches.size) {
        if (pendingArgs != null && services.isNotEmpty() && branches.isNotEmpty()) {
            chatViewModel.tryAutoConfirm(bookingViewModel)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            )
            .padding(8.dp)
    ) {
        LazyColumn(
            state = listState,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(messages) { msg ->
                ChatBubble(role = msg.role, message = msg.content)
            }
        }

        // Auto-scroll khi có tin nhắn mới
        LaunchedEffect(messages.size) {
            if (messages.isNotEmpty()) {
                coroutineScope.launch {
                    listState.animateScrollToItem(messages.size - 1)
                }
            }
        }

        // If AI proposed a booking, show a confirmation card above the input
        if (pendingArgs != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Bot gợi ý đặt lịch:")
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = pendingArgs ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { chatViewModel.confirmBooking(bookingViewModel) }) {
                            Text("Xác nhận")
                        }
                        OutlinedButton(onClick = { chatViewModel.cancelPendingBooking() }) {
                            Text("Hủy")
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(50),
                placeholder = { Text("Nhập tin nhắn...") },
            )
            Button(
                onClick = {
                    if (inputText.isNotBlank()) {
                        chatViewModel.sendUserMessage(inputText)
                        inputText = ""
                    }
                },
                shape = RoundedCornerShape(50),
            ) {
                Text("Gửi")
            }
        }
    }
}

@Composable
fun ChatBubble(role: String, message: String) {
    val isUser = role.lowercase() == "user"
    val backgroundColor = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .background(backgroundColor, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .widthIn(max = 250.dp)
        ) {
            Text(
                text = message,
                color = textColor,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
