package com.grolle.vpn.ui

import android.content.Intent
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grolle.vpn.core.ConfigParser
import com.grolle.vpn.core.GrolleVpnService
import com.grolle.vpn.core.ProfileStore
import com.grolle.vpn.core.VpnProfile
import com.grolle.vpn.core.VpnServer

@Composable
fun MainScreen() {
    var currentScreen by remember { mutableStateOf("main") }
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current

    var vpnProfile by remember { mutableStateOf(ProfileStore.getProfile(context)) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var keyInput by remember { mutableStateOf("") }

    var pingResult by remember { mutableStateOf<String?>(null) }
    var isPinging by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Добавить конфигурацию", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    label = { Text("Вставьте ключ или ссылку (https://...)") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Color(0xFF6C5CE7),
                        unfocusedBorderColor = Color.Gray
                    )
                )
            },
            containerColor = Color(0xFF111111), // Темный фон диалога
            confirmButton = {
                TextButton(onClick = {
                    val input = keyInput.trim()
                    if (input.isNotEmpty()) {
                        kotlin.concurrent.thread {
                            try {
                                val servers = ConfigParser.parseInput(input)
                                if (servers.isNotEmpty()) {
                                    val newProfile = VpnProfile(
                                        providerName = if (input.startsWith("http")) "Подписка" else "Мой провайдер",
                                        servers = servers,
                                        trafficUsed = "0 МБ",
                                        trafficTotal = "50 ГБ"
                                    )
                                    ProfileStore.saveProfile(context, newProfile)
                                    
                                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                                        vpnProfile = newProfile
                                        showAddDialog = false
                                        keyInput = ""
                                        clipboardManager.setText(AnnotatedString(""))
                                    }
                                }
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                }) { Text("Добавить", color = Color(0xFF6C5CE7)) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Отмена", color = Color.Gray) }
            }
        )
    }

    if (showInfoDialog && vpnProfile != null) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text(vpnProfile!!.providerName, color = Color.White) },
            text = {
                Column {
                    Text("Трафик: ${vpnProfile!!.trafficUsed} / ${vpnProfile!!.trafficTotal}", color = Color.LightGray)
                    Text("Истекает: ${vpnProfile!!.expiresAt}", color = Color.LightGray)
                    Text("Серверов: ${vpnProfile!!.servers.size}", color = Color.LightGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Ссылка на провайдера: https://t.me/example", color = Color(0xFF6C5CE7))
                }
            },
            containerColor = Color(0xFF111111),
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) { Text("Закрыть", color = Color(0xFF6C5CE7)) }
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
                pingResult = pingResult,
                isPinging = isPinging,
                onPingClick = {
                    isPinging = true
                    pingResult = null
                    Thread {
                        try {
                            val ip = vpnProfile?.servers?.firstOrNull()?.address ?: "8.8.8.8"
                            val process = Runtime.getRuntime().exec("/system/bin/ping -c 1 $ip")
                            process.waitFor()
                            val reader = process.inputStream.bufferedReader()
                            val output = reader.readText()
                            val timeLine = output.lines().find { it.contains("time=") }
                            val time = timeLine?.substringAfter("time=")?.substringBefore(" ms")
                            
                            isPinging = false
                            pingResult = if (time != null) "$time мс" else "Н/Д"
                        } catch (e: Exception) {
                            isPinging = false
                            pingResult = "Ошибка"
                        }
                    }.start()
                },
                onInfoClick = { showInfoDialog = true },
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
    pingResult: String?,
    isPinging: Boolean,
    onPingClick: () -> Unit,
    onInfoClick: () -> Unit,
    onAddConfig: () -> Unit,
    onSettings: () -> Unit,
    onProfile: () -> Unit
) {
    val context = LocalContext.current
    var isConnected by remember { mutableStateOf(false) }
    var selectedServer by remember { mutableStateOf<VpnServer?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().background(Color.Black) // АБСОЛЮТНО ЧЕРНЫЙ ФОН
    ) {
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
            Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .background(if (isConnected) Color(0xFF6C5CE7) else Color(0xFF1A1A1A), CircleShape)
                        .clickable {
                            isConnected = !isConnected
                            val intent = Intent(context, GrolleVpnService::class.java)
                            if (isConnected) {
                                intent.action = GrolleVpnService.ACTION_START
                                val srv = selectedServer ?: profile.servers.first()
                                intent.putExtra("SERVER_NAME", srv.name)
                                intent.putExtra("SERVER_ADDRESS", srv.address)
                                intent.putExtra("SERVER_PORT", srv.port)
                                intent.putExtra("SERVER_UUID", srv.uuid)
                                intent.putExtra("SERVER_SNI", srv.sni)
                                intent.putExtra("SERVER_PBK", srv.publicKey)
                                intent.putExtra("SERVER_SID", srv.shortId)
                                intent.putExtra("SERVER_FP", srv.fingerprint)
                                intent.putExtra("SERVER_SECURITY", srv.security)
                            } else {
                                intent.action = GrolleVpnService.ACTION_STOP
                            }
                            context.startService(intent)
                        },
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
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isPinging) "Проверка пинга..." else "Проверить пинг",
                        color = Color.Gray, fontSize = 14.sp,
                        modifier = Modifier.clickable { onPingClick() }
                    )
                    Text("Скрыть все", color = Color.Gray, fontSize = 14.sp)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Column(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF111111), RoundedCornerShape(12.dp)).padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.providerName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Автообновление - 1 ч.", color = Color.Gray, fontSize = 12.sp)
                        }
                        IconButton(onClick = onPingClick) { 
                            Icon(
                                imageVector = if (isPinging) Icons.Default.Refresh else Icons.Default.Speed, 
                                contentDescription = null, 
                                tint = if (isPinging) Color(0xFF6C5CE7) else Color.Gray
                            ) 
                        }
                        IconButton(onClick = onInfoClick) { 
                            Icon(Icons.Default.Info, contentDescription = null, tint = Color.Gray) 
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${profile.trafficUsed} / ${profile.trafficTotal}", color = Color.White, fontSize = 14.sp)
                        Text("Пинг: ${pingResult ?: "н/д"}", color = Color.Gray, fontSize = 14.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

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
        BottomNavBar(currentScreen = "main") { if (it == "profile") onProfile() }
    }
}

@Composable
fun ServerItem(server: VpnServer, isSelected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(32.dp).background(Color(0xFF222222), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = server.flag, fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(server.name, color = if (isSelected) Color(0xFF6C5CE7) else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text("${server.protocol} / TCP / REALITY", color = Color.Gray, fontSize = 12.sp)
        }
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
    }
}

// НИЖНЕЕ МЕНЮ - ТОЛЬКО ИКОНКИ, БЕЗ ТЕКСТА
@Composable
fun BottomNavBar(currentScreen: String, onScreenChange: (String) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF0A0A0A)).padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        Icon(
            imageVector = Icons.Default.Home,
            contentDescription = "Главная",
            tint = if (currentScreen == "main") Color.White else Color.Gray,
            modifier = Modifier.size(32.dp).clickable { onScreenChange("main") }
        )
        Icon(
            imageVector = Icons.Default.Person,
            contentDescription = "Профиль",
            tint = if (currentScreen == "profile") Color.White else Color.Gray,
            modifier = Modifier.size(32.dp).clickable { onScreenChange("profile") }
        )
    }
}

