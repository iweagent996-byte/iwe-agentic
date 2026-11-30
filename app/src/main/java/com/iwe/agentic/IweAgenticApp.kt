package com.iwe.agentic

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

/**
 * Application class untuk IWE Agentic
 * Wajib ada untuk inisialisasi Hilt Dependency Injection
 */
@HiltAndroidApp
class IweAgenticApp : Application() {

    override fun onCreate() {
        super.onCreate()

        // Setup Timber untuk logging (hanya di debug mode)
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }

        Timber.d("IweAgenticApp initialized")
    }
}