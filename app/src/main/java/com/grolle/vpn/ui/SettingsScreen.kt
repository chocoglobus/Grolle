package com.grolle.vpn.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF12121A))) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = Color.White)
            }
            Text("Настройки", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Column(modifier = Modifier.padding(16.dp)) {
            SettingSwitch(
                title = "Автозапуск",
                subtitle = "Запускать VPN при включении телефона",
                checked = autoStart,
                onCheckedChange = {
                    autoStart = it
                    prefs.edit().putBoolean("auto_start", it).apply()
                }
            )
            Divider(color = Color.DarkGray)
            SettingSwitch(
                title = "Блокировка DNS",
                subtitle = "Защита от утечек DNS-запросов",
                checked = blockDns,
                onCheckedChange = {
                    blockDns = it
                    prefs.edit().putBoolean("block_dns", it).apply()
                }
            )
            Divider(color = Color.DarkGray)
            SettingSwitch(
                title = "Kill Switch",
                subtitle = "Блокировать интернет при обрыве VPN",
                checked = killSwitch,
                onCheckedChange = {
                    killSwitch = it
                    prefs.edit().putBoolean("kill_switch", it).apply()
                }
            )
        }
    }
}

@Composable
fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 16.sp)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF6C5CE7))
        )
    }
}


