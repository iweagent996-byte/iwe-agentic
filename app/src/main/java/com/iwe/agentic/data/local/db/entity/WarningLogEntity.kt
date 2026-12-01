package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * WarningLog — satu baris peringatan / pembatasan dari TikTok
 * (blueprint Bab Data dan Mesin Keamanan).
 *
 * Satu peringatan menghentikan akun itu hari itu juga: cooldown
 * minimal 24 jam dan turun satu fase (lihat SafetyEngine).
 * [cooldownUntilMs] adalah epoch ms berakhirnya cooldown.
 */
@Entity(tableName = "bot_warning_logs")
data class WarningLogEntity(
    @PrimaryKey
    val id: String,
    val botAccountId: String,
    val botAccountUsername: String,
    val message: String,
    val cooldownUntilMs: Long,
    val createdAt: Long = System.currentTimeMillis()
)
