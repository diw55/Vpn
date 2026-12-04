package org.kt481.warpvpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import com.wireguard.android.backend.Backend
import com.wireguard.android.backend.GoBackend
import com.wireguard.config.Config
import java.io.ByteArrayInputStream

class WarpVpnService : VpnService() {
    private var backend: Backend? = null
    private var config: Config? = null

    override fun onCreate() {
        super.onCreate()
        backend = GoBackend(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val configText = intent?.getStringExtra("config")
        
        if (configText != null) {
            try {
                config = Config.parse(ByteArrayInputStream(configText.toByteArray()))
                val tunnel = config?.let { 
                    // สร้าง VPN Interface ผ่าน Library WireGuard
                    backend?.setState(
                        com.wireguard.config.Config.parse(ByteArrayInputStream(configText.toByteArray())), 
                        "kt_warp"
                    )
                }
                showNotification()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return START_STICKY
    }

    private fun showNotification() {
        val channelId = "vpn_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "VPN Service", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = Notification.Builder(this, channelId)
            .setContentTitle("KT Warp VPN")
            .setContentText("VPN is running...")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .build()
        startForeground(1, notification)
    }

    override fun onDestroy() {
        backend?.setState(null, "kt_warp")
        super.onDestroy()
    }
}
