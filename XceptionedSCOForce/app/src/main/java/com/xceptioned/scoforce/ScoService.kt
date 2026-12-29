package com.xceptioned.scoforce

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import android.os.IBinder

class ScoService : Service() {
    private lateinit var audioManager: AudioManager
    private val channelId = "sco_route_status"

    override fun onCreate() {
        super.onCreate()
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
        createChannel()
        startForeground(7, notification("Requesting Bluetooth communication route…"))
        requestScoRoute()
    }

    private fun requestScoRoute() {
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                val devices = audioManager.availableCommunicationDevices
                val bluetooth = devices.firstOrNull {
                    it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                    (Build.VERSION.SDK_INT >= 31 && it.type == AudioDeviceInfo.TYPE_BLE_HEADSET)
                }
                if (bluetooth == null) {
                    update("No Bluetooth communication device is currently available. Reconnect earbuds and retry.")
                    return
                }
                val ok = audioManager.setCommunicationDevice(bluetooth)
                update(if (ok) "Android accepted communication route: ${bluetooth.productName}"
                       else "Android rejected the communication route request.")
            } catch (e: SecurityException) {
                update("Permission error: grant Nearby devices permission.")
            } catch (e: Exception) {
                update("Routing error: ${e.javaClass.simpleName}: ${e.message}")
            }
        } else {
            @Suppress("DEPRECATION")
            run {
                audioManager.mode = AudioManager.MODE_IN_COMMUNICATION
                audioManager.startBluetoothSco()
                @Suppress("DEPRECATION")
                audioManager.isBluetoothScoOn = true
                update("Legacy Bluetooth SCO request sent. Android may take time to connect.")
            }
        }
    }

    private fun update(message: String) {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(7, notification(message))
    }

    private fun notification(message: String): Notification {
        return if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, channelId)
                .setContentTitle("Xceptioned SCO Force")
                .setContentText(message)
                .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
                .setOngoing(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("Xceptioned SCO Force")
                .setContentText(message)
                .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
                .setOngoing(true)
                .build()
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(channelId, "Bluetooth audio route", NotificationManager.IMPORTANCE_LOW)
            )
        }
    }

    override fun onDestroy() {
        if (Build.VERSION.SDK_INT >= 31) {
            audioManager.clearCommunicationDevice()
        } else {
            @Suppress("DEPRECATION")
            run {
                audioManager.stopBluetoothSco()
                @Suppress("DEPRECATION")
                audioManager.isBluetoothScoOn = false
                audioManager.mode = AudioManager.MODE_NORMAL
            }
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
