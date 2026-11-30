package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity Room untuk lisensi (fondasi penjualan, Tahap 1).
 * [mode] dan [plan] disimpan sebagai nama enum
 * (LicenseMode / LicensePlan). Tidak ada kolom harga — harga
 * langganan BELUM diputuskan dan tidak disimpan di sini.
 */
@Entity(tableName = "licenses")
data class LicenseEntity(
    @PrimaryKey
    val id: String,
    val ownerId: String,
    val mode: String,
    val plan: String,
    val activatedAt: Long,
    val expiresAt: Long? = null,
    val deviceId: String? = null,
    val maxDevices: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
)
