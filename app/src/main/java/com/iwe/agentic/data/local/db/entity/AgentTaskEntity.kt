package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity tugas agen.
 *
 * Status yang diizinkan (Blueprint Bab 5, satu himpunan status yang
 * sama di semua lapisan):
 * - PENDING: menunggu dieksekusi
 * - RUNNING: sedang dieksekusi
 * - DONE: selesai dan terverifikasi (dipakai di entity sebagai DONE;
 *   domain TaskStatus memakai nama COMPLETED untuk arti yang sama —
 *   penyatuan nama ini sengaja tidak dilakukan di Tahap 1)
 * - FAILED: gagal karena kesalahan sistem
 * - UNVERIFIED: eksekusi berhenti karena hasil langkah belum terbukti
 * - WAITING_APPROVAL: menunggu persetujuan pengguna (dipakai Tahap 4)
 *
 * [checkpointStepId] adalah id PlanStep terakhir yang selesai
 * (Blueprint Kelebihan 3). Bila service mati atau HP restart,
 * eksekusi dilanjutkan dari langkah setelah checkpoint ini, bukan
 * dari awal.
 */
@Entity(tableName = "agent_tasks")
data class AgentTaskEntity(
    @PrimaryKey
    val id: String,
    val scheduleId: String,
    val businessId: String,
    val taskType: String,
    val status: String,
    val errorMessage: String? = null,
    val startedAt: Long? = null,
    val completedAt: Long? = null,
    val result: String? = null,
    val checkpointStepId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
