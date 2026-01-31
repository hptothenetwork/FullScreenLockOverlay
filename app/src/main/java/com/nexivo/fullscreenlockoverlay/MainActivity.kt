package com.nexivo.fullscreenlockoverlay

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nexivo.fullscreenlockoverlay.databinding.ActivityMainBinding

/**
 * MainActivity - The main control panel for the overlay application
 * 
 * This activity allows users to:
 * 1. Request overlay permission (required for Android 6.0+)
 * 2. Start the overlay service
 * 3. Stop the overlay service
 * 4. View current status
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val OVERLAY_PERMISSION_REQUEST_CODE = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
        checkOverlayPermission()
    }

    private fun setupUI() {
        // Update status text
        updateStatus()

        // Request Permission Button
        binding.btnRequestPermission.setOnClickListener {
            requestOverlayPermission()
        }

        // Activate Overlay Button
        binding.btnActivateOverlay.setOnClickListener {
            if (canDrawOverlays()) {
                startOverlayService()
            } else {
                Toast.makeText(
                    this,
                    "Please grant overlay permission first!",
                    Toast.LENGTH_LONG
                ).show()
                requestOverlayPermission()
            }
        }

        // Deactivate Overlay Button (for testing - normally overlay dismisses itself)
        binding.btnDeactivateOverlay.setOnClickListener {
            stopOverlayService()
        }
    }

    /**
     * Check if we have overlay permission
     */
    private fun canDrawOverlays(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true // Permission not required for Android < 6.0
        }
    }

    /**
     * Request overlay permission from user
     */
    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
                startActivityForResult(intent, OVERLAY_PERMISSION_REQUEST_CODE)
            } else {
                Toast.makeText(this, "Permission already granted!", Toast.LENGTH_SHORT).show()
            }
        }
    }

    /**
     * Check overlay permission on startup
     */
    private fun checkOverlayPermission() {
        if (canDrawOverlays()) {
            binding.tvPermissionStatus.text = "✓ Overlay Permission: GRANTED"
            binding.btnRequestPermission.isEnabled = false
            binding.btnActivateOverlay.isEnabled = true
        } else {
            binding.tvPermissionStatus.text = "✗ Overlay Permission: NOT GRANTED"
            binding.btnRequestPermission.isEnabled = true
            binding.btnActivateOverlay.isEnabled = false
        }
    }

    /**
     * Start the overlay service
     */
    private fun startOverlayService() {
        val serviceIntent = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        updateStatus()
        Toast.makeText(this, "Overlay Activated!", Toast.LENGTH_SHORT).show()
    }

    /**
     * Stop the overlay service
     */
    private fun stopOverlayService() {
        val serviceIntent = Intent(this, OverlayService::class.java)
        stopService(serviceIntent)
        updateStatus()
        Toast.makeText(this, "Overlay Deactivated!", Toast.LENGTH_SHORT).show()
    }

    /**
     * Update status indicator
     */
    private fun updateStatus() {
        val isServiceRunning = OverlayService.isRunning
        if (isServiceRunning) {
            binding.tvStatus.text = "🔴 OVERLAY ACTIVE"
            binding.tvStatus.setTextColor(getColor(android.R.color.holo_red_dark))
        } else {
            binding.tvStatus.text = "🟢 OVERLAY DISMISSED"
            binding.tvStatus.setTextColor(getColor(android.R.color.holo_green_dark))
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == OVERLAY_PERMISSION_REQUEST_CODE) {
            checkOverlayPermission()
        }
    }

    override fun onResume() {
        super.onResume()
        checkOverlayPermission()
        updateStatus()
    }
}
