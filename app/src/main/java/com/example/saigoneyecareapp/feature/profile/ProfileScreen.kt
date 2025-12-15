package com.example.saigoneyecareapp.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.saigoneyecareapp.domain.model.Profile

private val BrandGreen = Color(0xFF006241)

@Composable
fun ProfileScreen(
    navController: NavController,
    user: Profile,
    viewModel: ProfileViewModel,
    onEdit: () -> Unit,
    onAppointments: () -> Unit,
    onFeedback: () -> Unit,
    onSettings: () -> Unit,
    onLogout: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {

        // Avatar + Name + Email + Back button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(8.dp))

            Avatar(profileImageUrl = user.profileImageUrl, initials = initialsFromName(user.fullName))
            Spacer(modifier = Modifier.height(12.dp))
            Text(user.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(user.email, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(24.dp))

        ProfileRow(Icons.Default.Edit, "Chỉnh sửa", onEdit)
        ProfileRow(Icons.Default.EventNote, "Lịch hẹn", onAppointments)
        ProfileRow(Icons.Default.Feedback, "Feedback", onFeedback)
        ProfileRow(Icons.Default.Settings, "Cài đặt", onSettings)
        ProfileRow(
            Icons.Default.ExitToApp,
            "Đăng xuất",
            onLogout,
            labelColor = Color.Red,
            iconTint = Color.Red
        )
    }
}

@Composable
private fun Avatar(profileImageUrl: String?, initials: String, size: Int = 88) {
    if (!profileImageUrl.isNullOrEmpty()) {
        AsyncImage(
            model = profileImageUrl,
            contentDescription = "Avatar",
            modifier = Modifier.size(size.dp).clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier.size(size.dp).clip(CircleShape).background(BrandGreen.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                initials,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = BrandGreen
            )
        }
    }
}

@Composable
private fun ProfileRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    labelColor: Color = Color.Black,
    iconTint: Color = BrandGreen
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint)
        Spacer(modifier = Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge, color = labelColor, modifier = Modifier.weight(1f))
    }
}

private fun initialsFromName(name: String): String {
    val parts = name.trim().split("\\s+".toRegex())
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(1).uppercase()
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
    }
}
