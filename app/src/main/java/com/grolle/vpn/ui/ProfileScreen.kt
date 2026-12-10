package com.grolle.vpn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen() {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.Black).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        
        // Аватарка
        Box(
            modifier = Modifier.size(100.dp).background(Color(0xFF1A1A1A), RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF6C5CE7), modifier = Modifier.size(60.dp))
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Пользователь", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Анонимный режим", color = Color.Gray, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(32.dp))

        // Карточка 1 - Время
        StatCard(
            icon = Icons.Default.Timer,
            title = "Время сессии",
            value = "00:00:00",
            color = Color(0xFF6C5CE7)
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Карточка 2 - Трафик
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SmallStatCard(
                icon = Icons.Default.ArrowDownward,
                title = "Скачано",
                value = "0.00 МБ",
                color = Color(0xFF00E676),
                modifier = Modifier.weight(1f)
            )
            SmallStatCard(
                icon = Icons.Default.ArrowUpward,
                title = "Отправлено",
                value = "0.00 МБ",
                color = Color(0xFFFF5252),
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Text("Grolle VPN v1.0.0", color = Color.DarkGray, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun StatCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF111111), RoundedCornerShape(12.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(32.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, color = Color.Gray, fontSize = 14.sp)
            Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SmallStatCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.background(Color(0xFF111111), RoundedCornerShape(12.dp)).padding(16.dp)
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, color = Color.Gray, fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

