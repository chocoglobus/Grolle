package com.grolle.vpn.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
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
        Box(modifier = Modifier.size(100.dp).background(Color(0xFF1A1A1A), RoundedCornerShape(50)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF6C5CE7), modifier = Modifier.size(60.dp))
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Пользователь", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Анонимный режим", color = Color.Gray, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(32.dp))

        // Карточка времени
        StatCard(Icons.Default.Timer, "Время сессии", "00:00:00", Color(0xFF6C5CE7))
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // График трафика (Canvas)
        Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF111111), RoundedCornerShape(12.dp)).padding(16.dp)) {
            Text("Скорость (МБ/с)", color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                val path = Path()
                path.moveTo(0f, size.height)
                // Рисуем красивую волну (заглушка)
                val points = listOf(0.2f, 0.5f, 0.3f, 0.8f, 0.4f, 0.9f, 0.6f, 0.2f)
                points.forEachIndexed { index, value ->
                    val x = (size.width / (points.size - 1)) * index
                    val y = size.height - (size.height * value)
                    path.lineTo(x, y)
                }
                drawPath(path = path, color = Color(0xFF6C5CE7), style = Stroke(width = 4f))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SmallStatCard(Icons.Default.ArrowDownward, "Скачано", "0.00 МБ", Color(0xFF00E676), Modifier.weight(1f))
            SmallStatCard(Icons.Default.ArrowUpward, "Отправлено", "0.00 МБ", Color(0xFFFF5252), Modifier.weight(1f))
        }
        
        Spacer(modifier = Modifier.weight(1f))
        Text("Grolle VPN v1.0.0", color = Color.DarkGray, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun StatCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, value: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF111111), RoundedCornerShape(12.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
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
    Column(modifier = modifier.background(Color(0xFF111111), RoundedCornerShape(12.dp)).padding(16.dp)) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(title, color = Color.Gray, fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}
