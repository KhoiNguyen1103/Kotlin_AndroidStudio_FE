package com.example.saigoneyecare.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
//Định nghĩa hệ thống màu sắc, chữ, theme của app.
//Toàn bộ UI dùng MaterialTheme để đồng bộ thiết kế.

@Composable
fun SaigonEyeCareTheme (content: @Composable () -> Unit){
    MaterialTheme (
        colorScheme = lightColorScheme(),
        typography = Typography(),
        content = content
    )
}