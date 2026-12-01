package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * ActionLog — satu baris riwayat aksi pasukan bot (blueprint Bab Data).
 *
 * Tujuannya audit: iwe bisa menjawab kapan pun "akun mana
 * mengerjakan apa, dan apa buktinya?" [result] memakai status yang
 * sama dengan TaskPlan: DONE / UNVERIFIED / FAILED. [evidenceText]
 * adalah teks bukti yang dibaca ResultVerifier, bila ada.
 */
@Entity(tableName = "bot_action_logs")
data class ActionLogEntity(
    @PrimaryKey
    val id: String,
    val botAccountId: String,
    val botAccountUsername: String,
    val action: String,
    val target: String,
    val result: String,
    val evidenceText: String? = null,
    val reason: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
