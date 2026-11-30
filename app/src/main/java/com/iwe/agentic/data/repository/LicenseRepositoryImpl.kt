package com.iwe.agentic.data.repository

import com.iwe.agentic.data.local.db.dao.LicenseDao
import com.iwe.agentic.data.local.db.entity.LicenseEntity
import com.iwe.agentic.domain.model.License
import com.iwe.agentic.domain.model.LicenseMode
import com.iwe.agentic.domain.model.LicensePlan
import com.iwe.agentic.domain.repository.LicenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementasi Room untuk LicenseRepository (fondasi penjualan,
 * Tahap 1). Tanpa backend, tanpa pembayaran.
 */
@Singleton
class LicenseRepositoryImpl @Inject constructor(
    private val licenseDao: LicenseDao
) : LicenseRepository {

    override fun getLicense(): Flow<License?> =
        licenseDao.getLicense().map { it?.toDomain() }

    override suspend fun getLicenseOnce(): License? =
        licenseDao.getLicenseOnce()?.toDomain()

    override suspend fun saveLicense(license: License) {
        licenseDao.insertLicense(license.toEntity())
    }

    override suspend fun getOrCreateOwnerLicense(ownerId: String): License {
        val existing = licenseDao.getLicenseOnce()?.toDomain()
        if (existing != null) return existing
        val ownerLicense = License(
            id = "license-owner",
            ownerId = ownerId,
            mode = LicenseMode.OWNER,
            plan = LicensePlan.OWNER,
            expiresAt = null
        )
        licenseDao.insertLicense(ownerLicense.toEntity())
        return ownerLicense
    }

    private fun LicenseEntity.toDomain(): License = License(
        id = id,
        ownerId = ownerId,
        mode = runCatching { LicenseMode.valueOf(mode) }.getOrDefault(LicenseMode.OWNER),
        plan = runCatching { LicensePlan.valueOf(plan) }.getOrDefault(LicensePlan.OWNER),
        activatedAt = activatedAt,
        expiresAt = expiresAt,
        deviceId = deviceId,
        maxDevices = maxDevices,
        createdAt = createdAt
    )

    private fun License.toEntity(): LicenseEntity = LicenseEntity(
        id = id,
        ownerId = ownerId,
        mode = mode.name,
        plan = plan.name,
        activatedAt = activatedAt,
        expiresAt = expiresAt,
        deviceId = deviceId,
        maxDevices = maxDevices,
        createdAt = createdAt
    )
}
