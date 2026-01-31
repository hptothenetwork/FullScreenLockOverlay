package com.nexivo.fullscreenlockoverlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.CountDownTimer
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat

import android.content.pm.ServiceInfo

/**
 * OverlayService - The heart of the application
 * 
 * This service:
 * 1. Runs in the background as a foreground service
 * 2. Creates a full-screen overlay that blocks all system interactions
 * 3. Provides an internal button to dismiss the overlay
 * 4. Implements bonus features: auto-dismiss timer and PIN unlock
 */
class OverlayService : Service() {

    companion object {
        var isRunning = false
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "overlay_service_channel"
        private const val AUTO_DISMISS_SECONDS = 30 // 30 seconds auto-dismiss
        private const val CORRECT_PIN = "1234" // Default PIN for bonus feature
    }

    private lateinit var windowManager: WindowManager
    private var overlayView: View? = null
    private var countDownTimer: CountDownTimer? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Start as foreground service (Required for Android 14+ with service type)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                createNotification(),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, createNotification())
        }
        
        // Show the overlay
        showOverlay()
        
        return START_STICKY
    }

    /**
     * Create notification for foreground service
     */
    private fun createNotification(): Notification {
        // Create notification channel for Android 8.0+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Overlay Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Running overlay lock screen"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }

        // Create intent to open main activity
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            notificationIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Overlay Active")
            .setContentText("Full-screen overlay is running")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    /**
     * Show the full-screen overlay
     * This is the main functionality - creates an unbreakable overlay
     */
    private fun showOverlay() {
        // Inflate the overlay layout
        val inflater = getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        overlayView = inflater.inflate(R.layout.overlay_layout, null)

        // Configure window parameters for MAXIMUM blocking power
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                // Android 8.0+ requires TYPE_APPLICATION_OVERLAY
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                // Older Android versions use TYPE_SYSTEM_ALERT
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
            },
            // These flags are CRITICAL for blocking all interactions
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.CENTER

        // Add the overlay to the window
        windowManager.addView(overlayView, params)

        // Make overlay focusable to capture all touch events
        overlayView?.isFocusableInTouchMode = true
        overlayView?.requestFocus()

        // Setup UI elements
        setupOverlayUI()

        // Start auto-dismiss timer (BONUS FEATURE)
        startAutoDismissTimer()
    }

    /**
     * Setup overlay UI components
     */
    private fun setupOverlayUI() {
        val btnDismiss = overlayView?.findViewById<Button>(R.id.btnDismiss)
        val btnUnlockWithPin = overlayView?.findViewById<Button>(R.id.btnUnlockWithPin)
        val etPin = overlayView?.findViewById<EditText>(R.id.etPin)
        val tvTimer = overlayView?.findViewById<TextView>(R.id.tvTimer)
        val tvStatus = overlayView?.findViewById<TextView>(R.id.tvStatus)

        // Start pulse animation (Premium touch)
        val pulseAnimation = android.view.animation.AnimationUtils.loadAnimation(this, R.anim.pulse)
        tvStatus?.startAnimation(pulseAnimation)

        // Main dismiss button
        btnDismiss?.setOnClickListener {
            tvStatus?.clearAnimation()
            dismissOverlay()
        }

        // PIN unlock button (BONUS FEATURE)
        btnUnlockWithPin?.setOnClickListener {
            val enteredPin = etPin?.text.toString()
            if (enteredPin == CORRECT_PIN) {
                Toast.makeText(this, "✓ PIN Correct! Unlocking...", Toast.LENGTH_SHORT).show()
                dismissOverlay()
            } else {
                Toast.makeText(this, "✗ Wrong PIN! Try again.", Toast.LENGTH_SHORT).show()
                etPin?.text?.clear()
            }
        }

        // Intercept back button press (prevent dismissal)
        overlayView?.setOnKeyListener { _, keyCode, event ->
            // Block ALL key events
            true
        }

        // Block all touch events outside the overlay
        overlayView?.setOnTouchListener { _, _ ->
            true // Consume all touch events
        }
    }

    /**
     * Start auto-dismiss countdown timer (BONUS FEATURE)
     */
    private fun startAutoDismissTimer() {
        val tvTimer = overlayView?.findViewById<TextView>(R.id.tvTimer)
        
        countDownTimer = object : CountDownTimer(AUTO_DISMISS_SECONDS * 1000L, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsRemaining = millisUntilFinished / 1000
                tvTimer?.text = "Auto-dismiss in: ${secondsRemaining}s"
            }

            override fun onFinish() {
                tvTimer?.text = "Time's up! Auto-dismissing..."
                dismissOverlay()
            }
        }.start()
    }

    /**
     * Dismiss the overlay and stop the service
     */
    private fun dismissOverlay() {
        try {
            // Cancel timer
            countDownTimer?.cancel()
            
            // Remove overlay from window
            if (overlayView != null) {
                windowManager.removeView(overlayView)
                overlayView = null
            }
            
            // Stop the service
            stopForeground(true)
            stopSelf()
            
            Toast.makeText(this, "Overlay Dismissed!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        
        // Clean up
        countDownTimer?.cancel()
        if (overlayView != null) {
            try {
                windowManager.removeView(overlayView)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
