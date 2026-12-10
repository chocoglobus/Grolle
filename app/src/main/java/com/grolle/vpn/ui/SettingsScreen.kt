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
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = "Назад", tint = Color.White)
            }
            Text("Настройки", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Column(modifier = Modifier.padding(16.dp)) {
            SettingSwitch(
                title = "Автозапуск",
                subtitle = "Запускать VPN при включении телефона",
                checked = autoStart,
                onCheckedChange = { autoStart = it; prefs.edit().putBoolean("auto_start", it).apply() },
                onInfoClick = { dialogTitle = "Автозапуск"; dialogText = "Если включено, VPN будет автоматически подключаться при загрузке системы Android." }
            )
            Divider(color = Color.DarkGray)
            SettingSwitch(
                title = "Блокировка DNS",
                subtitle = "Защита от утечек DNS-запросов",
                checked = blockDns,
                onCheckedChange = { blockDns = it; prefs.edit().putBoolean("block_dns", it).apply() },
                onInfoClick = { dialogTitle = "Блокировка DNS"; dialogText = "Предотвращает утечку DNS-запросов через провайдера, направляя их через VPN-туннель." }
            )
            Divider(color = Color.DarkGray)
            SettingSwitch(
                title = "Kill Switch",
                subtitle = "Блокировать интернет при обрыве VPN",
                checked = killSwitch,
                onCheckedChange = { killSwitch = it; prefs.edit().putBoolean("kill_switch", it).apply() },
                onInfoClick = { dialogTitle = "Kill Switch"; dialogText = "Если соединение с VPN оборвется, доступ к интернету будет полностью заблокирован, чтобы трафик не пошел напрямую." }
            )
            Divider(color = Color.DarkGray)
            SettingSwitch(
                title = "Раздельное туннелирование",
                subtitle = "Выбор приложений для VPN",
                checked = splitTunnel,
                onCheckedChange = { splitTunnel = it; prefs.edit().putBoolean("split_tunnel", it).apply() },
                onInfoClick = { dialogTitle = "Туннелирование"; dialogText = "Позволяет выбрать, какие приложения будут использовать VPN, а какие — обычное подключение." }
            )
        }
    }
}

@Composable
fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, onInfoClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).clickable { onInfoClick() }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontSize = 16.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
            }
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF6C5CE7), checkedTrackColor = Color(0xFF6C5CE7).copy(alpha = 0.5f))
        )
    }
}

