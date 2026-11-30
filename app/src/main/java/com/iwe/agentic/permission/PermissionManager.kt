package com.iwe.agentic.permission

import android.Manifest
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import com.iwe.agentic.automation.accessibility.ServiceManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manager untuk menangani semua permission yang dibutuhkan IWE Agentic
 */
@Singleton
class PermissionManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val serviceManager: ServiceManager
) {

    // State untuk UI
    val isOverlayGranted: MutableState<Boolean> = mutableStateOf(checkOverlayPermission())
    val isNotificationGranted: MutableState<Boolean> = mutableStateOf(checkNotificationPermission())
    val isAccessibilityGranted: MutableState<Boolean> = mutableStateOf(serviceManager.isServiceReady())

    /**
     * Cek apakah permission Overlay (SYSTEM_ALERT_WINDOW) sudah diberikan
     */
    fun checkOverlayPermission(): Boolean {
        return Settings.canDrawOverlays(context)
    }

    /**
     * Minta permission Overlay
     */
    fun requestOverlayPermission() {
        if (!checkOverlayPermission()) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            )
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    /**
     * Cek apakah permission Notifikasi sudah diberikan (Android 13+)
     */
    fun checkNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                    android.content.pm.PackageManager.PERMISSION_GRANTED
        }
        return true // Di bawah Android 13 tidak perlu runtime permission
    }

    /**
     * Minta permission Notifikasi
     */
    fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Note: Untuk runtime permission, biasanya dihandle di Activity dengan
            // rememberMultiplePermissionsState dari Accompanist.
            // Method ini sebagai fallback manual.
            Toast.makeText(context, "Izinkan notifikasi di settings", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Cek apakah Accessibility Service sudah aktif.
     * Memakai ServiceManager.isServiceReady() (service instance sedang terikat),
     * karena ServiceManager tidak punya isServiceEnabled().
     */
    fun checkAccessibilityPermission(): Boolean {
        return serviceManager.isServiceReady()
    }

    /**
     * Buka settings Accessibility.
     * Diimplementasikan di sini dengan context aplikasi, karena
     * ServiceManager tidak punya openAccessibilitySettings().
     */
    fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    }

    /**
     * Refresh semua status permission
     */
    fun refreshAllPermissions() {
        isOverlayGranted.value = checkOverlayPermission()
        isNotificationGranted.value = checkNotificationPermission()
        isAccessibilityGranted.value = serviceManager.isServiceReady()
    }
}
