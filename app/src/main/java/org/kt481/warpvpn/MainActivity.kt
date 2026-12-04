package org.kt481.warpvpn

import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : AppCompatActivity() {
    private lateinit var statusText: TextView
    private lateinit var btnToggle: Button
    private var isVpnRunning = false

    private val vpnPermissionLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            startVpnService()
        } else {
            statusText.text = "Status: PERMISSION DENIED"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 250, 60, 50)
            setBackgroundColor(Color.parseColor("#0a0a0a"))
        }
        
        statusText = TextView(this).apply {
            text = "Status: DISCONNECTED"
            textSize = 24f
            setTextColor(Color.RED)
            setPadding(0, 0, 0, 50)
        }
        
        btnToggle = Button(this).apply {
            text = "START VPN (WARP)"
            textSize = 20f
            setBackgroundColor(Color.parseColor("#1DB954"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                if (!isVpnRunning) {
                    val intent = VpnService.prepare(this@MainActivity)
                    if (intent != null) {
                        vpnPermissionLauncher.launch(intent)
                    } else {
                        startVpnService()
                    }
                } else {
                    stopVpnService()
                }
            }
        }
        
        layout.addView(statusText)
        layout.addView(btnToggle)
        setContentView(layout)
    }

    private fun startVpnService() {
        // ตัวอย่าง Config WARP (มึงต้องเอามาใส่เอง)
        val warpConfig = """
    [Interface]
    PrivateKey = 0JutCdwhDkA704jY5Z1bTsah/CBX9Bs1n5pDxQZk1Xg=
    Address = 172.16.0.2/32
    DNS = 1.1.1.1, 1.0.0.1
    MTU = 1280

    [Peer]
    PublicKey = bmXOC+F1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo=
    AllowedIPs = 0.0.0.0/0, ::/0
    Endpoint = engage.cloudflareclient.com: 2408
    PersistentKeepalive = 25
""".trimIndent()

        val intent = Intent(this, WarpVpnService::class.java)
        intent.putExtra("config", warpConfig)
        startService(intent)
        
        isVpnRunning = true
        statusText.text = "Status: CONNECTING..."
        statusText.setTextColor(Color.YELLOW)
        btnToggle.text = "STOP VPN"
        btnToggle.setBackgroundColor(Color.RED)
        
        btnToggle.postDelayed({
            statusText.text = "Status: CONNECTED (WARP)"
            statusText.setTextColor(Color.GREEN)
        }, 1500)
    }

    private fun stopVpnService() {
        stopService(Intent(this, WarpVpnService::class.java))
        isVpnRunning = false
        statusText.text = "Status: DISCONNECTED"
        statusText.setTextColor(Color.RED)
        btnToggle.text = "START VPN (WARP)"
        btnToggle.setBackgroundColor(Color.parseColor("#1DB954"))
    }
}
