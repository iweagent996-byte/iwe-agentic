package com.iwe.agentic.domain.model

/**
 * BotTask — satu potong pekerjaan pasukan bot #22 (Tahap 3).
 *
 * Satu [BotOrder] yang besar TIDAK dikerjakan satu akun sendirian:
 * [OrderSplitter] memecahnya menjadi beberapa BotTask, satu per akun
 * bot, masing-masing dibatasi cap harian akun itu (Safety Engine)
 * dan jumlah per sesi order itu (drip-feed). BotTask menyimpan
 * checkpoint terakhir ([checkpointStepId]) supaya sesi bisa
 * dilanjutkan dari langkah terakhir yang selesai, bukan dari awal
 * (lihat PlanExecutor).
 *
 * Aturan hitung yang dipegang teguh: hanya aksi dengan status
 * COMPLETED yang terverifikasi yang menambah [completedVerified].
 * UNVERIFIED tidak pernah dihitung sukses — lihat
 * [OrderProgressTracker].
 */
data class BotTask(
    val id: String,
    /** Order #23 yang memotong tugas ini (atau "" untuk tugas manual). */
    val orderId: String,
    val botAccountId: String,
    val botAccountUsername: String,
    val target: String,
    val action: BotActionType,
    /** Jumlah unit yang ditugaskan ke akun ini di sesi ini. */
    val quantity: Int,
    /** Jumlah unit yang sudah terverifikasi selesai di tugas ini. */
    val completedVerified: Int = 0,
    val status: BotTaskStatus = BotTaskStatus.PENDING,
    /** Id langkah TaskPlan terakhir yang selesai (checkpoint resume). */
    val checkpointStepId: String? = null,
    /** Nomor sesi drip-feed (0, 1, 2, ...) di dalam order ini. */
    val sessionIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class BotTaskStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    PARTIAL,
    UNVERIFIED,
    FAILED,
    CANCELLED
}

/**
 * Laporan satu sesi kerja scheduler (Tahap 3, blueprint Bab Cara Kerja).
 * [processed] = unit yang dicoba; [verified] = yang terverifikasi
 * DONE; [failed] = gagal setelah retry; [unverified] = aksi jalan
 * tapi bukti tidak terbaca (tidak dihitung sukses).
 */
data class SessionReport(
    val orderId: String,
    val processed: Int = 0,
    val verified: Int = 0,
    val failed: Int = 0,
    val unverified: Int = 0,
    val stoppedByKillSwitch: Boolean = false,
    val message: String? = null
)
