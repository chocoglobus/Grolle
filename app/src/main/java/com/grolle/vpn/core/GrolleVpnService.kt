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
            ACTION_START -> startVpn(intent)
            ACTION_STOP -> stopVpn()
        }
        return START_STICKY
    }

    private fun startVpn(intent: Intent) {
        if (singBoxProcess != null) return

        try {
            val builder = Builder()
            builder.setSession("Grolle VPN")
                .addAddress("172.19.0.1", 30)
                .addRoute("0.0.0.0", 0)
                .addDnsServer("1.1.1.1")
            vpnInterface = builder.establish()

            // Получаем данные из MainScreen
            val server = VpnServer(
                name = intent.getStringExtra("SERVER_NAME") ?: "Unknown",
                protocol = "VLESS",
                address = intent.getStringExtra("SERVER_ADDRESS") ?: "1.2.3.4",
                port = intent.getIntExtra("SERVER_PORT", 443),
                uuid = intent.getStringExtra("SERVER_UUID") ?: "",
                sni = intent.getStringExtra("SERVER_SNI") ?: "",
                security = intent.getStringExtra("SERVER_SECURITY") ?: "none",
                publicKey = intent.getStringExtra("SERVER_PBK") ?: "",
                shortId = intent.getStringExtra("SERVER_SID") ?: "",
                fingerprint = intent.getStringExtra("SERVER_FP") ?: "chrome"
            )

            val config = SingBoxConfigGenerator.generateConfig(server)
            val configFile = File(filesDir, "config.json")
            configFile.writeText(config)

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

