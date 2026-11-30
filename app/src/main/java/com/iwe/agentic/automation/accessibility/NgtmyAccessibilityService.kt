package com.iwe.agentic.automation.accessibility

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject

@AndroidEntryPoint
class NgtmyAccessibilityService : AccessibilityService() {

    @Inject
    lateinit var serviceManager: ServiceManager

    override fun onServiceConnected() {
        super.onServiceConnected()
        Timber.d("✅ Accessibility Service Connected")

        // Daftarkan instance service ini ke manager
        serviceManager.setService(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Nanti kita pakai ini untuk membaca notifikasi atau perubahan layar
    }

    override fun onInterrupt() {
        Timber.w("⚠️ Accessibility Service Interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        Timber.d("❌ Accessibility Service Destroyed")

        // Hapus instance saat service mati
        serviceManager.clearService()
    }
}