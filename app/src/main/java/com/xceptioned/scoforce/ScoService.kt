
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
    private val notificationId = 7

    override fun onCreate() {
        super.onCreate()

        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager

        createNotificationChannel()

        startForeground(
            notificationId,
            createNotification("Requesting Bluetooth audio route...")
        )

        requestBluetoothRoute()
    }

    private fun requestBluetoothRoute() {

        if (Build.VERSION.SDK_INT >= 31) {

            try {
                val devices = audioManager.availableCommunicationDevices

                val bluetoothDevice = devices.firstOrNull {
                    it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO
                }

                if (bluetoothDevice == null) {
                    updateNotification(
                        "No Bluetooth SCO device available. Reconnect earbuds."
                    )
                    return
                }

                val success =
                    audioManager.setCommunicationDevice(bluetoothDevice)

                if (success) {
                    updateNotification(
                        "Bluetooth communication route accepted: " +
                        bluetoothDevice.productName
                    )
                } else {
                    updateNotification(
                        "Android rejected the Bluetooth route request."
                    )
                }

            } catch (e: Exception) {
                updateNotification(
                    "Routing error: ${e.message}"
                )
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {

            val channel = NotificationChannel(
                channelId,
                "Bluetooth Audio Routing",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager =
                getSystemService(NOTIFICATION_SERVICE) as NotificationManager

            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(message: String): Notification {

        return Notification.Builder(this, channelId)
            .setContentTitle("Xceptioned SCO Force")
            .setContentText(message)
            .setSmallIcon(android.R.drawable.stat_sys_data_bluetooth)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(message: String) {

        val manager =
            getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        manager.notify(
            notificationId,
            createNotification(message)
        )
    }

    override fun onDestroy() {

        if (Build.VERSION.SDK_INT >= 31) {
            audioManager.clearCommunicationDevice()
        }

        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
