package com.grolle.vpn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainScreen() {
    // Состояние подключения (пока просто переключатель для визуала)
    var isConnected by remember { mutableStateOf(false) }
    
    // Состояние выбранного сервера
    var selectedServer by remember { mutableStateOf("Нидерланды #1") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // ==========================================
        // ВЕРХНЯЯ ПАНЕЛЬ (Инфо и Настройки)
        // ==========================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 48.dp), // Отступ под статус-бар
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = { /* TODO: Экран О приложении */ }) {
                Text("О приложении", color = Color.Black, fontSize = 14.sp)
            }
            TextButton(onClick = { /* TODO: Экран Настроек */ }) {
                Text("Настройки", color = Color.Black, fontSize = 14.sp)
            }
        }

        // ==========================================
        // ЦЕНТР (Круглая кнопка подключения)
        // ==========================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f), // Занимает всё свободное место
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .background(
                        color = if (isConnected) Color.White else Color(0xFF333333),
                        shape = CircleShape
                    )
                    .border(
                        width = 4.dp,
                        color = if (isConnected) Color.Black else Color(0xFF666666),
                        shape = CircleShape
                    )
                    .clickable { isConnected = !isConnected },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (isConnected) {
                        Text(
                            text = "00:00:00",
                            color = Color.Black,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Подключено",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    } else {
                        Text(
                            text = "Подключить",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // ==========================================
        // СПИСОК СЕРВЕРОВ (Белый интерфейс)
        // ==========================================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Серверы",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color.Black,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // Пример одного сервера
            ServerItem(
                name = "Нидерланды #1",
                isSelected = selectedServer == "Нидерланды #1",
                onClick = { selectedServer = "Нидерланды #1" }
            )
            Spacer(modifier = Modifier.height(8.dp))
            ServerItem(
                name = "Германия #2",
                isSelected = selectedServer == "Германия #2",
                onClick = { selectedServer = "Германия #2" }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ==========================================
        // НИЖНЯЯ ПАНЕЛЬ (Провайдер, Трафик, Пинг, Инфо)
        // ==========================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF0F0F0)) // Светло-серый фон
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Панель провайдера
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color.Black, RoundedCornerShape(8.dp))
                            .border(2.dp, Color.White, RoundedCornerShape(8.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Провайдер", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("15.5 ГБ / 50 ГБ", fontSize = 12.sp, color = Color.Gray)
                    }
                }

                // Кнопки Инфо и Пинг
                Row {
                    TextButton(onClick = { /* TODO: Пинг */ }) {
                        Text("Пинг", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { /* TODO: Инфо о провайдере */ }) {
                        Text("Инфо", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // ==========================================
        // САМЫЙ НИЗ (Главная и Профиль)
        // ==========================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black)
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Text("Главная", color = Color.White, fontWeight = FontWeight.Bold)
            Text("Профиль", color = Color.Gray)
        }
    }
}

@Composable
fun ServerItem(name: String, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .background(Color.White)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.Red else Color.LightGray,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            color = Color.Black,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

