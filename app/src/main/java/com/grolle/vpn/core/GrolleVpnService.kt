package com.grolle.vpn.core

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat

class GrolleVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private var isRunning = false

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
        if (isRunning) return

        try {
            // Здесь в будущем мы будем запускать ядро Sing-box.
            // Пока мы просто создаем виртуальный сетевой интерфейс (туннель),
            // чтобы Android понял, что VPN запущен.
            
            val builder = Builder()
            builder.setSession("Grolle VPN")
                .addAddress("10.0.0.2", 24)
                .addRoute("0.0.0.0", 0)
                .addDnsServer("1.1.1.1")
            
            vpnInterface = builder.establish()
            isRunning = true
            
            createNotification()
            sendBroadcast(Intent("VPN_STATUS_CHANGED").putExtra("status", "connected"))

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun stopVpn() {
        if (!isRunning) return
        
        try {
            vpnInterface?.close()
            vpnInterface = null
            isRunning = false
            
            stopForeground(true)
            sendBroadcast(Intent("VPN_STATUS_CHANGED").putExtra("status", "disconnected"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Grolle VPN Статус",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val stopIntent = Intent(this, GrolleVpnService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this, 0, stopIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Grolle VPN")
            .setContentText("Подключено к серверу")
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

