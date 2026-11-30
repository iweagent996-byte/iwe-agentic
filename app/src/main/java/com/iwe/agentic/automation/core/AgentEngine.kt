package com.iwe.agentic.automation.core

import com.iwe.agentic.automation.accessibility.ServiceManager
import com.iwe.agentic.automation.platform.tiktok.TikTokAutomator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * AgentEngine: Otak utama yang mengorkestrasi semua automator.
 */
@Singleton
class AgentEngine @Inject constructor(
    private val tikTokAutomator: TikTokAutomator,
    private val serviceManager: ServiceManager
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Cek kesiapan sistem sebelum bekerja
     */
    fun isReady(): Boolean {
        return serviceManager.isServiceReady()
    }

    /**
     * Contoh Task: Test Posting TikTok
     */
    fun executeTestTikTokPost(caption: String) {
        if (!isReady()) {
            Timber.e("🧠 Agent Engine: Accessibility Service not ready!")
            return
        }

        scope.launch {
            Timber.d("🧠 Agent Engine: Starting Test Task...")

            val result = tikTokAutomator.postPhotoStory(
                imagePath = "",
                caption = caption
            )

            if (result.isSuccess) {
                Timber.d("🧠 Agent Engine: Task Success!")
            } else {
                // FIX: Gunakan errorMessageOrNull() atau toString()
                val errorMsg = result.errorMessageOrNull() ?: result.toString()
                Timber.e("🧠 Agent Engine: Task Failed - $errorMsg")
            }
        }
    }
}