package com.grolle.vpn.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grolle.vpn.core.ConfigParser
import com.grolle.vpn.core.VpnProfile
import com.grolle.vpn.core.VpnServer

@Composable
fun MainScreen() {
    var currentScreen by remember { mutableStateOf("main") }
    var vpnProfile by remember { mutableStateOf<VpnProfile?>(null) }
    
    // Состояние для диалогового окна добавления ключа
    var showAddDialog by remember { mutableStateOf(false) }
    var keyInput by remember { mutableStateOf("") }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Добавить конфигурацию") },
            text = {
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    label = { Text("Вставьте ключ (vless://...)") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (keyInput.startsWith("vless://")) {
                        val server = ConfigParser.parseVlessLink(keyInput)
                        if (server != null) {
                            // Создаем профиль провайдера (пока фейковый трафик)
                            vpnProfile = VpnProfile(
                                providerName = "Мой провайдер",
                                servers = listOf(server),
                                trafficUsed = "0 МБ",
                                trafficTotal = "50 ГБ"
                            )
                            showAddDialog = false
                            keyInput = ""
                        }
                    }
                }) { Text("Добавить") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Отмена") }
            }
        )
    }

    when (currentScreen) {
        "settings" -> SettingsScreen(onBack = { currentScreen = "main" })
        "profile" -> {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f)) { ProfileScreen() }
                BottomNavBar(currentScreen) { currentScreen = it }
            }
        }
        else -> {
            MainContent(
                profile = vpnProfile,
                onAddConfig = { showAddDialog = true },
                onSettings = { currentScreen = "settings" },
                onProfile = { currentScreen = "profile" }
            )
        }
    }
}

@Composable
fun MainContent(
    profile: VpnProfile?,
    onAddConfig: () -> Unit,
    onSettings: () -> Unit,
    onProfile: () -> Unit
) {
    var isConnected by remember { mutableStateOf(false) }
    var selectedServer by remember { mutableStateOf<VpnServer?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF12121A)) // Темный фон как на референсе
    ) {
        // ВЕРХНЯЯ ПАНЕЛЬ
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 48.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Настройки", tint = Color.White)
            }
            IconButton(onClick = onAddConfig) {
                Icon(Icons.Default.Add, contentDescription = "Добавить", tint = Color.White)
            }
        }

        if (profile == null) {
            // ЭКРАН, ЕСЛИ НЕТ КОНФИГА
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Нет добавленных конфигураций", color = Color.Gray, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onAddConfig,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C5CE7)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Добавить ключ", color = Color.White)
                    }
                }
            }
        } else {
            // КРУГЛАЯ КНОПКА
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .background(if (isConnected) Color(0xFF6C5CE7) else Color(0xFF1E1E2D), CircleShape)
                        .clickable { isConnected = !isConnected },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = if (isConnected) Icons.Default.Close else Icons.Default.PowerSettingsNew,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isConnected) "ОТКЛЮЧИТЬ" else "ПОДКЛЮЧИТЬ",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (isConnected) {
                            Text("05:43:46", color = Color.LightGray, fontSize = 14.sp)
                        }
                    }
                }
            }

            // ИНФО О ПРОВАЙДЕРЕ
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Проверить пинг", color = Color.Gray, fontSize = 14.sp)
                    Text("Скрыть все", color = Color.Gray, fontSize = 14.sp)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Панель провайдера
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E1E2D), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.providerName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Автообновление - 1 ч.", color = Color.Gray, fontSize = 12.sp)
                        }
                        IconButton(onClick = { }) { Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.Gray) }
                        IconButton(onClick = { }) { Icon(Icons.Default.Speed, contentDescription = null, tint = Color.Gray) }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${profile.trafficUsed} / ${profile.trafficTotal}", color = Color.White, fontSize = 14.sp)
                        Text("Истекает: Неизвестно", color = Color.Gray, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // СПИСОК СЕРВЕРОВ
                    profile.servers.forEach { server ->
                        ServerItem(
                            server = server,
                            isSelected = selectedServer == server,
                            onClick = { selectedServer = server }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        
        BottomNavBar(currentScreen = "main") { 
            if (it == "profile") onProfile()
        }
    }
}

@Composable
fun ServerItem(server: VpnServer, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Флажок (заглушка) и иконка страны
        Box(
            modifier = Modifier.size(24.dp).background(Color.Gray, CircleShape)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(server.name, color = if (isSelected) Color(0xFF6C5CE7) else Color.White, fontSize = 16.sp)
            Text("${server.protocol} / TCP / REALITY", color = Color.Gray, fontSize = 12.sp)
        }
        Text("н/д", color = Color.Gray, fontSize = 12.sp)
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
    }
}

@Composable
fun BottomNavBar(currentScreen: String, onScreenChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF1E1E2D)).padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        Text(
            "Главная",
            color = if (currentScreen == "main") Color.White else Color.Gray,
            modifier = Modifier.clickable { onScreenChange("main") }
        )
        Text(
            "Профиль",
            color = if (currentScreen == "profile") Color.White else Color.Gray,
            modifier = Modifier.clickable { onScreenChange("profile") }
        )
    }
}

