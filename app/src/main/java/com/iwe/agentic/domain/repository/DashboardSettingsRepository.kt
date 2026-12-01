package com.iwe.agentic.domain.repository

import com.iwe.agentic.domain.model.DashboardSettings

/** Repository pengaturan dashboard #23 (satu baris). */
interface DashboardSettingsRepository {
    suspend fun getSettings(): DashboardSettings?
    suspend fun saveSettings(settings: DashboardSettings)
}
