package com.xceptioned.scoforce

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.view.Gravity
import android.graphics.Typeface

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 48, 36, 48)
        }
        val title = TextView(this).apply {
            text = "Xceptioned SCO Force"
            textSize = 25f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "Ready. Connect your Bluetooth earbuds first."
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 32)
        }
        val start = Button(this).apply {
            text = "REQUEST BLUETOOTH SCO"
            setOnClickListener { requestStart() }
        }
        val stop = Button(this).apply {
            text = "STOP / RELEASE AUDIO ROUTE"
            setOnClickListener {
                stopService(Intent(this@MainActivity, ScoService::class.java))
                status.text = "SCO request stopped. Android will choose the route."
            }
        }
        val note = TextView(this).apply {
            text = "Important: this requests Android's communication audio route. It cannot force apps such as Camera or WhatsApp to use Bluetooth input if those apps choose their own recording source."
            textSize = 13f
            setPadding(0, 28, 0, 0)
        }
        layout.addView(title)
        layout.addView(status)
        layout.addView(start)
        layout.addView(stop)
        layout.addView(note)
        setContentView(layout)

        val permissions = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= 31 &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.BLUETOOTH_CONNECT)
        }
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (permissions.isNotEmpty()) requestPermissions(permissions.toTypedArray(), 10)
    }

    private fun requestStart() {
        if (Build.VERSION.SDK_INT >= 31 &&
            checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
            status.text = "Bluetooth permission is required. Grant Nearby devices permission and try again."
            requestPermissions(arrayOf(Manifest.permission.BLUETOOTH_CONNECT), 11)
            return
        }
        val intent = Intent(this, ScoService::class.java)
        try {
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
            status.text = "SCO request sent. Check the service notification for the result."
        } catch (e: Exception) {
            status.text = "Could not start: ${e.javaClass.simpleName}: ${e.message}"
        }
    }
}
