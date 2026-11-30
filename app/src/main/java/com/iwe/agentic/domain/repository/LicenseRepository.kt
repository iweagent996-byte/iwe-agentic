package com.iwe.agentic.domain.repository

import com.iwe.agentic.domain.model.License
import kotlinx.coroutines.flow.Flow

/**
 * Repository lisensi (fondasi penjualan, Tahap 1).
 * Implementasi: LicenseRepositoryImpl (Room). Tanpa backend.
 */
interface LicenseRepository {
    fun getLicense(): Flow<License?>

    suspend fun getLicenseOnce(): License?

    suspend fun saveLicense(license: License)

    /**
     * Ambil lisensi yang ada, atau buat lisensi mode OWNER bila belum
     * ada sama sekali — supaya pemakaian Itik saat ini tidak berubah.
     */
    suspend fun getOrCreateOwnerLicense(ownerId: String = License.OWNER_ID): License
}
