package com.grolle.vpn.ui

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
    var showManualDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    
    var keyInput by remember { mutableStateOf("") }
    var manualName by remember { mutableStateOf("") }
    var manualAddress by remember { mutableStateOf("") }
    var manualPort by remember { mutableStateOf("443") }
    var manualUuid by remember { mutableStateOf("") }
    var manualSni by remember { mutableStateOf("") }
    var manualPbk by remember { mutableStateOf("") }

    var pings by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var isPingingAll by remember { mutableStateOf(false) }

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val srv = vpnProfile?.servers?.firstOrNull()
            if (srv != null) {
                val intent = Intent(context, GrolleVpnService::class.java).apply {
                    action = GrolleVpnService.ACTION_START
                    putExtra("SERVER_ADDRESS", srv.address)
                    putExtra("SERVER_PORT", srv.port)
                    putExtra("SERVER_UUID", srv.uuid)
                    putExtra("SERVER_SNI", srv.sni)
                    putExtra("SERVER_PBK", srv.publicKey)
                    putExtra("SERVER_SID", srv.shortId)
                    putExtra("SERVER_FP", srv.fingerprint)
                    putExtra("SERVER_SECURITY", srv.security)
                }
                context.startService(intent)
            }
        } else {
            Toast.makeText(context, "Разрешение на VPN отклонено", Toast.LENGTH_SHORT).show()
        }
    }

    fun pingAllServers() {
        if (vpnProfile == null) return
        isPingingAll = true
        pings = emptyMap()
        kotlin.concurrent.thread {
            val newPings = mutableMapOf<String, String>()
            vpnProfile!!.servers.forEach { server ->
                try {
                    val process = Runtime.getRuntime().exec("/system/bin/ping -c 1 -W 2 ${server.address}")
                    process.waitFor()
                    val output = process.inputStream.bufferedReader().readText()
                    val timeLine = output.lines().find { it.contains("time=") }
                    val time = timeLine?.substringAfter("time=")?.substringBefore(" ms")
                    newPings[server.address] = if (time != null) "$time мс" else "Н/Д"
                } catch (e: Exception) {
                    newPings[server.address] = "Ошибка"
                }
                android.os.Handler(android.os.Looper.getMainLooper()).post { pings = newPings.toMap() }
            }
            isPingingAll = false
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Добавить конфигурацию", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = keyInput,
                    onValueChange = { keyInput = it },
                    label = { Text("Вставьте ключ или ссылку") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFF6C5CE7), unfocusedBorderColor = Color.Gray)
                )
            },
            containerColor = Color(0xFF111111),
            confirmButton = {
                TextButton(onClick = {
                    val input = keyInput.trim()
                    if (input.isNotEmpty()) {
                        kotlin.concurrent.thread {
                            try {
                                val servers = ConfigParser.parseInput(input)
                                if (servers.isNotEmpty()) {
                                    val newProfile = VpnProfile(providerName = if (input.startsWith("http")) "Подписка" else "Мой провайдер", servers = servers, trafficUsed = "0 МБ", trafficTotal = "50 ГБ")
                                    ProfileStore.saveProfile(context, newProfile)
                                    android.os.Handler(android.os.Looper.getMainLooper()).post {
                                        vpnProfile = newProfile
                                        showAddDialog = false
                                        keyInput = ""
                                        clipboardManager.setText(AnnotatedString(""))
                                        pingAllServers()
                                    }
                                }
                            } catch (e: Exception) { e.printStackTrace() }
                        }
                    }
                }) { Text("Добавить", color = Color(0xFF6C5CE7)) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Отмена", color = Color.Gray) } }
        )
    }

    if (showManualDialog) {
        AlertDialog(
            onDismissRequest = { showManualDialog = false },
            title = { Text("Создать вручную", color = Color.White) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    ManualField("Название", manualName) { manualName = it }
                    ManualField("Адрес (IP)", manualAddress) { manualAddress = it }
                    ManualField("Порт", manualPort) { manualPort = it }
                    ManualField("UUID", manualUuid) { manualUuid = it }
                    ManualField("SNI", manualSni) { manualSni = it }
                    ManualField("Public Key", manualPbk) { manualPbk = it }
                }
            },
            containerColor = Color(0xFF111111),
            confirmButton = {
                TextButton(onClick = {
                    if (manualAddress.isNotEmpty() && manualUuid.isNotEmpty()) {
                        val server = VpnServer(name = if (manualName.isEmpty()) "Мой сервер" else manualName, protocol = "VLESS", address = manualAddress, port = manualPort.toIntOrNull() ?: 443, uuid = manualUuid, sni = manualSni, security = if (manualPbk.isNotEmpty()) "reality" else "none", publicKey = manualPbk, flag = "🛠")
                        val newProfile = VpnProfile(providerName = "Ручная настройка", servers = listOf(server), trafficUsed = "0 МБ", trafficTotal = "Безлимит")
                        ProfileStore.saveProfile(context, newProfile)
                        vpnProfile = newProfile
                        showManualDialog = false
                        pingAllServers()
                    } else {
                        Toast.makeText(context, "Заполните Адрес и UUID", Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Сохранить", color = Color(0xFF6C5CE7)) }
            },
            dismissButton = { TextButton(onClick = { showManualDialog = false }) { Text("Отмена", color = Color.Gray) } }
        )
    }

    if (showInfoDialog && vpnProfile != null) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text(vpnProfile!!.providerName, color = Color.White) },
            text = { Column { Text("Трафик: ${vpnProfile!!.trafficUsed} / ${vpnProfile!!.trafficTotal}", color = Color.LightGray); Text("Серверов: ${vpnProfile!!.servers.size}", color = Color.LightGray) } },
            containerColor = Color(0xFF111111),
            confirmButton = { TextButton(onClick = { showInfoDialog = false }) { Text("Закрыть", color = Color(0xFF6C5CE7)) } }
        )
    }

    when (currentScreen) {
        "settings" -> SettingsScreen(onBack = { currentScreen = "main" })
        "profile" -> { Column(modifier = Modifier.fillMaxSize()) { Box(modifier = Modifier.weight(1f)) { ProfileScreen() }; BottomNavBar(currentScreen) { currentScreen = it } } }
        else -> {
            MainContent(
                profile = vpnProfile, pings = pings, isPingingAll = isPingingAll,
                onPingAllClick = { pingAllServers() }, onInfoClick = { if (vpnProfile != null) showInfoDialog = true },
                onAddConfig = { showAddDialog = true }, onManualConfig = { showManualDialog = true },
                onSettings = { currentScreen = "settings" }, onProfile = { currentScreen = "profile" },
                onConnectClick = {
                    if (vpnProfile == null || vpnProfile!!.servers.isEmpty()) { Toast.makeText(context, "Сначала добавьте сервер", Toast.LENGTH_SHORT).show(); return@MainContent }
                    val intent = VpnService.prepare(context)
                    if (intent != null) { vpnPermissionLauncher.launch(intent) } else {
                        val srv = vpnProfile!!.servers.first()
                        val startIntent = Intent(context, GrolleVpnService::class.java).apply {
                            action = GrolleVpnService.ACTION_START
                            putExtra("SERVER_ADDRESS", srv.address); putExtra("SERVER_PORT", srv.port); putExtra("SERVER_UUID", srv.uuid); putExtra("SERVER_SNI", srv.sni); putExtra("SERVER_PBK", srv.publicKey); putExtra("SERVER_SID", srv.shortId); putExtra("SERVER_FP", srv.fingerprint); putExtra("SERVER_SECURITY", srv.security)
                        }
                        context.startService(startIntent)
                    }
                }
            )
        }
    }
}

@Composable
fun ManualField(label: String, value: String, onValueChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onValueChange, label = { Text(label) },
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = Color(0xFF6C5CE7), unfocusedBorderColor = Color.Gray)
    )
}

@Composable
fun MainContent(
    profile: VpnProfile?, pings: Map<String, String>, isPingingAll: Boolean,
    onPingAllClick: () -> Unit, onInfoClick: () -> Unit, onAddConfig: () -> Unit,
    onManualConfig: () -> Unit, onSettings: () -> Unit, onProfile: () -> Unit, onConnectClick: () -> Unit
) {
    var isConnected by remember { mutableStateOf(false) }
    var selectedServer by remember { mutableStateOf<VpnServer?>(null) }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 48.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, contentDescription = "Настройки", tint = Color.White) }
            Row {
                IconButton(onClick = onManualConfig) { Icon(Icons.Default.Build, contentDescription = "Вручную", tint = Color.Gray) }
                IconButton(onClick = onAddConfig) { Icon(Icons.Default.Add, contentDescription = "Добавить", tint = Color.White) }
            }
        }

        Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier.size(220.dp).background(if (isConnected) Color(0xFF6C5CE7) else Color(0xFF1A1A1A), CircleShape).clickable { isConnected = !isConnected; onConnectClick() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = if (isConnected) Icons.Default.Close else Icons.Default.PowerSettingsNew, contentDescription = null, tint = Color.White, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = if (isConnected) "ОТКЛЮЧИТЬ" else "ПОДКЛЮЧИТЬ", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (profile == null) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Нет добавленных конфигураций", color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onAddConfig, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6C5CE7))) { Text("Добавить ключ", color = Color.White) }
                    Button(onClick = onManualConfig, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF333333))) { Text("Вручную", color = Color.White) }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(modifier = Modifier.fillMaxWidth().background(Color(0xFF111111), RoundedCornerShape(12.dp)).padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.providerName, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("VPNTYPE / Подписка", color = Color.Gray, fontSize = 12.sp)
                        }
                        IconButton(onClick = onPingAllClick) { Icon(if (isPingingAll) Icons.Default.Refresh else Icons.Default.Speed, null, tint = if (isPingingAll) Color(0xFF6C5CE7) else Color.Gray) }
                        IconButton(onClick = onInfoClick) { Icon(Icons.Default.Info, null, tint = Color.Gray) }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${profile.trafficUsed} / ${profile.trafficTotal}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(progress = 0.3f, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), color = Color(0xFF6C5CE7), trackColor = Color(0xFF222222))
                }
                Spacer(modifier = Modifier.height(16.dp))
                profile.servers.forEach { server ->
                    ServerItem(server = server, isSelected = selectedServer == server, ping = pings[server.address], onClick = { selectedServer = server })
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        BottomNavBar(currentScreen = "main") { if (it == "profile") onProfile() }
    }
}

@Composable
fun ServerItem(server: VpnServer, isSelected: Boolean, ping: String?, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(32.dp).background(Color(0xFF222222), CircleShape), contentAlignment = Alignment.Center) { Text(text = server.flag, fontSize = 18.sp) }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(server.name, color = if (isSelected) Color(0xFF6C5CE7) else Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            Text("${server.protocol} / TCP / REALITY", color = Color.Gray, fontSize = 12.sp)
        }
        if (ping != null) {
            Text(text = ping, color = if (ping.contains("мс")) Color.Green else Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(end = 8.dp))
        }
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
    }
}

@Composable
fun BottomNavBar(currentScreen: String, onScreenChange: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF0A0A0A)).padding(vertical = 16.dp), horizontalArrangement = Arrangement.SpaceAround) {
        Icon(imageVector = Icons.Default.Home, contentDescription = "Главная", tint = if (currentScreen == "main") Color.White else Color.Gray, modifier = Modifier.size(32.dp).clickable { onScreenChange("main") })
        Icon(imageVector = Icons.Default.Person, contentDescription = "Профиль", tint = if (currentScreen == "profile") Color.White else Color.Gray, modifier = Modifier.size(32.dp).clickable { onScreenChange("profile") })
    }
}

