package com.grolle.vpn.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var autoStart by remember { mutableStateOf(prefs.getBoolean("auto_start", false)) }
    var blockDns by remember { mutableStateOf(prefs.getBoolean("block_dns", true)) }
    var killSwitch by remember { mutableStateOf(prefs.getBoolean("kill_switch", false)) }
    var splitTunnel by remember { mutableStateOf(prefs.getBoolean("split_tunnel", false)) }
    var tcpFastOpen by remember { mutableStateOf(prefs.getBoolean("tcp_fast_open", true)) }
    var muxEnabled by remember { mutableStateOf(prefs.getBoolean("mux_enabled", false)) }

    var dialogTitle by remember { mutableStateOf<String?>(null) }
    var dialogText by remember { mutableStateOf("") }

    if (dialogTitle != null) {
        AlertDialog(
            onDismissRequest = { dialogTitle = null },
            title = { Text(dialogTitle!!, color = Color.White) },
            text = { Text(dialogText, color = Color.LightGray) },
            containerColor = Color(0xFF111111),
            confirmButton = { TextButton(onClick = { dialogTitle = null }) { Text("Понятно", color = Color(0xFF6C5CE7)) } }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Назад", tint = Color.White) }
            Text("Настройки", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Column(modifier = Modifier.padding(16.dp)) {
            SettingSwitch("Автозапуск", "Запускать VPN при включении", autoStart, { autoStart = it; prefs.edit().putBoolean("auto_start", it).apply() }) { dialogTitle = "Автозапуск"; dialogText = "Автоматически подключает VPN при загрузке телефона." }
            SettingSwitch("Блокировка DNS", "Защита от утечек DNS", blockDns, { blockDns = it; prefs.edit().putBoolean("block_dns", it).apply() }) { dialogTitle = "Блокировка DNS"; dialogText = "Запрещает утечку DNS-запросов через провайдера." }
            SettingSwitch("Kill Switch", "Блокировать интернет при обрыве", killSwitch, { killSwitch = it; prefs.edit().putBoolean("kill_switch", it).apply() }) { dialogTitle = "Kill Switch"; dialogText = "Если VPN отключится, интернет будет полностью заблокирован." }
            SettingSwitch("Раздельное туннелирование", "Выбор приложений для VPN", splitTunnel, { splitTunnel = it; prefs.edit().putBoolean("split_tunnel", it).apply() }) { dialogTitle = "Раздельное туннелирование"; dialogText = "Позволяет выбрать, какие приложения используют VPN." }
            SettingSwitch("TCP Fast Open", "Ускорение соединения", tcpFastOpen, { tcpFastOpen = it; prefs.edit().putBoolean("tcp_fast_open", it).apply() }) { dialogTitle = "TCP Fast Open"; dialogText = "Ускоряет установку соединения за счет отправки данных в SYN-пакете." }
            SettingSwitch("Mux (Мультиплексирование)", "Объединение соединений", muxEnabled, { muxEnabled = it; prefs.edit().putBoolean("mux_enabled", it).apply() }) { dialogTitle = "Mux"; dialogText = "Объединяет несколько соединений в одно для снижения задержек." }
        }
    }
}

@Composable
fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, onInfoClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Column(modifier = Modifier.weight(1f).clickable { onInfoClick() }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
            }
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF6C5CE7), checkedTrackColor = Color(0xFF6C5CE7).copy(alpha = 0.5f)))
    }
}

