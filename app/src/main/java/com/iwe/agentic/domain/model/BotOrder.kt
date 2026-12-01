package com.iwe.agentic.domain.model

/**
 * BotTarget — satu target engagement: username atau video TikTok
 * yang diminta untuk di-follow / di-like.
 *
 * [source] membedakan order yang dimasukkan manual oleh iwe
 * ([BotOrderSource.MANUAL]) dari order yang nanti datang dari
 * dashboard #23 ([BotOrderSource.DASHBOARD_23]).
 */
data class BotTarget(
    val id: String,
    /** Username target (misalnya "worthit.nih") atau URL/id video. */
    val target: String,
    val action: BotActionType,
    val source: BotOrderSource = BotOrderSource.MANUAL,
    val createdAt: Long = System.currentTimeMillis()
)

enum class BotOrderSource {
    MANUAL,
    DASHBOARD_23
}

/**
 * BotOrder — FONDASI #23, bukan dashboard #23 itu sendiri.
 *
 * Di Tahap 0-1 ini BotOrder hanya berupa bentuk data: satu order
 * berisi satu target, satu aksi, dan satu jumlah. Belum ada UI
 * pelanggan, belum ada pembayaran, belum ada API publik, belum ada
 * pembagian order ke banyak akun bot (itu Tahap 3-4). Dashboard #23
 * nanti membaca dan menulis BotOrder ini, dan hanya boleh
 * menampilkan "selesai" ke pelanggan bila statusnya COMPLETED dan
 * terverifikasi — UNVERIFIED tidak pernah dijual sebagai sukses.
 */
data class BotOrder(
    val id: String,
    val target: String,
    val action: BotActionType,
    /** Jumlah unit yang diminta (misalnya 100 follow). */
    val quantity: Int,
    /** Jumlah unit yang sudah terverifikasi selesai. */
    val completedVerified: Int = 0,
    val status: BotOrderStatus = BotOrderStatus.PENDING,
    val source: BotOrderSource = BotOrderSource.MANUAL,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class BotOrderStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    UNVERIFIED,
    FAILED
}
