package com.orejita.orientationlock

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.view.View
import android.view.WindowManager

/**
 * Mantiene una ventana invisible (0x0, sin foco ni toques) por encima de todo.
 * Android usa la orientación pedida por la ventana visible más alta, así que
 * todas las apps quedan forzadas a la orientación elegida.
 */
class OrientationService : Service() {

    private var overlay: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIF_ID, buildNotification())
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        addOverlay()
        return START_STICKY
    }

    private fun addOverlay() {
        if (overlay != null) return
        val wm = getSystemService(WINDOW_SERVICE) as WindowManager
        val view = View(this)
        val params = WindowManager.LayoutParams(
            0, 0,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
            PixelFormat.TRANSLUCENT
        )
        // Cambia aquí la orientación forzada:
        //  SCREEN_ORIENTATION_PORTRAIT          -> vertical
        //  SCREEN_ORIENTATION_REVERSE_PORTRAIT  -> vertical invertido
        //  SCREEN_ORIENTATION_LANDSCAPE         -> horizontal
        params.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        wm.addView(view, params)
        overlay = view
    }

    override fun onDestroy() {
        overlay?.let {
            (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(it)
        }
        overlay = null
        super.onDestroy()
    }

    private fun buildNotification(): Notification {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Orientation Lock", NotificationManager.IMPORTANCE_MIN)
        )
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_rotate)
            .setContentTitle("Orientación bloqueada en vertical")
            .setOngoing(true)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "orientation_lock"
        private const val NOTIF_ID = 1
    }
}
