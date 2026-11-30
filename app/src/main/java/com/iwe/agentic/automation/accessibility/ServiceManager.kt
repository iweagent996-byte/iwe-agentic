package com.iwe.agentic.automation.accessibility

import android.accessibilityservice.AccessibilityService
import javax.inject.Inject
import javax.inject.Singleton

/**
 * ServiceManager: Menyimpan instance AccessibilityService yang aktif
 * agar bisa digunakan oleh ActionPerformer dan Automator lainnya.
 */
@Singleton
class ServiceManager @Inject constructor() {

    private var currentService: AccessibilityService? = null

    fun setService(service: AccessibilityService?) {
        currentService = service
    }

    fun getService(): AccessibilityService? {
        return currentService
    }

    fun isServiceReady(): Boolean {
        return currentService != null
    }

    fun clearService() {
        currentService = null
    }
}