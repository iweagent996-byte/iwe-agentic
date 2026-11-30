package com.iwe.agentic.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.iwe.agentic.data.local.db.entity.LicenseEntity
import kotlinx.coroutines.flow.Flow

/**
 * DAO lisensi (fondasi penjualan, Tahap 1).
 * Aplikasi ini memakai satu lisensi aktif per perangkat.
 */
@Dao
interface LicenseDao {
    @Query("SELECT * FROM licenses LIMIT 1")
    fun getLicense(): Flow<LicenseEntity?>

    @Query("SELECT * FROM licenses LIMIT 1")
    suspend fun getLicenseOnce(): LicenseEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLicense(license: LicenseEntity)

    @Update
    suspend fun updateLicense(license: LicenseEntity)

    @Query("DELETE FROM licenses")
    suspend fun deleteAll()
}
