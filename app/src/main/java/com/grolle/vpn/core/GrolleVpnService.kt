package com.grolle.vpn.core

import android.app.*
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import java.io.File

class GrolleVpnService : VpnService() {
    private var vpnInterface: ParcelFileDescriptor? = null
    private var singBoxProcess: Process? = null

    companion object {
        const val CHANNEL_ID = "grolle_vpn_channel"
        const val NOTIFICATION_ID = 1
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startVpn()
            ACTION_STOP -> stopVpn()
        }
        return START_STICKY
    }

    private fun startVpn() {
        if (singBoxProcess != null) return

        try {
            // 1. Создаем TUN интерфейс
            val builder = Builder()
            builder.setSession("Grolle VPN")
                .addAddress("172.19.0.1", 30)
                .addRoute("0.0.0.0", 0)
                .addDnsServer("1.1.1.1")
            vpnInterface = builder.establish()

            // 2. Генерируем конфиг (пока заглушка)
            val config = SingBoxConfigGenerator.generateConfig(
                VpnServer("Test", "VLESS", "1.2.3.4", 443)
            )
            val configFile = File(filesDir, "config.json")
            configFile.writeText(config)

            // 3. Запускаем бинарник sing-box
            val nativeLibDir = applicationInfo.nativeLibraryDir
            val singBoxBinary = File(nativeLibDir, "libsing-box.so")

            val processBuilder = ProcessBuilder(
                singBoxBinary.absolutePath,
                "run",
                "-c",
                configFile.absolutePath
            )
            processBuilder.redirectErrorStream(true)
            singBoxProcess = processBuilder.start()

            createNotification()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopVpn() {
        singBoxProcess?.destroy()
        singBoxProcess = null
        vpnInterface?.close()
        vpnInterface = null
        stopForeground(true)
    }

    private fun createNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Grolle VPN", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val stopIntent = Intent(this, GrolleVpnService::class.java).apply { action = ACTION_STOP }
        val stopPendingIntent = PendingIntent.getService(this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Grolle VPN")
            .setContentText("Защищенное соединение")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Отключить", stopPendingIntent)
            .setOngoing(true)
            .build()
        startForeground(NOTIFICATION_ID, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopVpn()
    }
}
