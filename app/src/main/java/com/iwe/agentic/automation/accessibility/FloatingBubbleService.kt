package com.iwe.agentic.automation.accessibility

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.iwe.agentic.R
import timber.log.Timber

/**
 * Floating Bubble Service
 * Menampilkan indikator melayang bahwa automation sedang berjalan
 */
class FloatingBubbleService : Service() {

    companion object {
        private const val CHANNEL_ID = "floating_bubble_channel"
        private const val NOTIFICATION_ID = 101
    }

    private var windowManager: WindowManager? = null
    private var bubbleView: View? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification())
        createBubble()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        removeBubble()
    }

    // ============ PRIVATE METHODS ============

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Floating Bubble",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Indikator automation IWE Agentic"
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setContentTitle("IWE Agentic Active")
        .setContentText("Automation service is running...")
        .setSmallIcon(R.drawable.ic_launcher_foreground) // Ganti dengan icon kamu jika ada
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

    private fun createBubble() {
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

        // Buat view sederhana (TextView) untuk bubble
        bubbleView = TextView(this).apply {
            text = "🤖"
            textSize = 24f
            setPadding(16, 16, 16, 16)
            setBackgroundColor(0x80000000.toInt()) // Hitam transparan
            setTextColor(0xFFFFFFFF.toInt()) // Putih
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 100
        }

        windowManager?.addView(bubbleView, params)
        Timber.d("Floating bubble created")
    }

    private fun removeBubble() {
        bubbleView?.let {
            windowManager?.removeView(it)
        }
        bubbleView = null
        Timber.d("Floating bubble removed")
    }
}