package com.iwe.agentic.data.repository

import com.iwe.agentic.data.local.db.dao.DashboardSettingsDao
import com.iwe.agentic.data.local.db.entity.DashboardSettingsEntity
import com.iwe.agentic.domain.model.DashboardSettings
import com.iwe.agentic.domain.repository.DashboardSettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DashboardSettingsRepositoryImpl @Inject constructor(
    private val dashboardSettingsDao: DashboardSettingsDao
) : DashboardSettingsRepository {

    override suspend fun getSettings(): DashboardSettings? =
        dashboardSettingsDao.getSettings(DashboardSettings.DEFAULT_ID)?.toDomain()

    override suspend fun saveSettings(settings: DashboardSettings) {
        dashboardSettingsDao.insertSettings(DashboardSettingsEntity.fromDomain(settings))
    }
}
