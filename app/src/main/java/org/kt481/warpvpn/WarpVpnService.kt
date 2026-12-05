
package org.kt481.warpvpn

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import android.net.VpnService
import com.wireguard.android.backend.Backend
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.io.ByteArrayInputStream

class WarpVpnService : VpnService() {

    private var backend: Backend? = null
    private var config: Config? = null

    private val tunnel = object : Tunnel {
        override fun getName(): String {
            return "kt_warp"
        }

        override fun onStateChange(newState: Tunnel.State) {
            // Tunnel state callback
        }
    }

    override fun onCreate() {
        super.onCreate()
        backend = GoBackend(this)
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        showNotification()

        val configText = intent?.getStringExtra("config")

        if (configText.isNullOrBlank()) {
            stopSelf()
            return START_NOT_STICKY
        }

        try {
            val parsedConfig = Config.parse(
                ByteArrayInputStream(configText.toByteArray(Charsets.UTF_8))
            )

            config = parsedConfig

            backend?.setState(
                tunnel,
                Tunnel.State.UP,
                parsedConfig
            )

        } catch (e: Exception) {
            e.printStackTrace()
            stopSelf()
            return START_NOT_STICKY
        }

        return START_STICKY
    }

    private fun showNotification() {
        val channelId = "vpn_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "VPN Service",
                NotificationManager.IMPORTANCE_LOW
            )

            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
        }

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            Notification.Builder(this)
        }

        val notification = builder
            .setContentTitle("KT Warp VPN")
            .setContentText("VPN is running...")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .build()

        startForeground(1, notification)
    }

    override fun onDestroy() {
        try {
            backend?.setState(
                tunnel,
                Tunnel.State.DOWN,
                null
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }

        super.onDestroy()
    }
}
