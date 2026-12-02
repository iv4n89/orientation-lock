package com.orejita.orientationlock

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var toggle: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("prefs", MODE_PRIVATE)
        val pad = (16 * resources.displayMetrics.density).toInt()

        val info = TextView(this).apply {
            text = "1) Concede el permiso de superposición.\n2) Activa el bloqueo.\n" +
                "Todas las apps se quedarán en vertical."
        }
        val permission = Button(this).apply {
            text = "Conceder permiso de superposición"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        }
        toggle = Switch(this).apply {
            text = "Forzar vertical en todas las apps"
            isChecked = prefs.getBoolean("enabled", false) && Settings.canDrawOverlays(this@MainActivity)
            setOnCheckedChangeListener { _, on ->
                if (on && !Settings.canDrawOverlays(this@MainActivity)) {
                    isChecked = false
                    Toast.makeText(this@MainActivity, "Falta el permiso de superposición", Toast.LENGTH_LONG).show()
                    return@setOnCheckedChangeListener
                }
                prefs.edit().putBoolean("enabled", on).apply()
                val svc = Intent(this@MainActivity, OrientationService::class.java)
                if (on) startForegroundService(svc) else stopService(svc)
            }
        }

        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(pad, pad, pad, pad)
            addView(info)
            addView(permission)
            addView(toggle)
        })

        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 0)
        }
    }
}
