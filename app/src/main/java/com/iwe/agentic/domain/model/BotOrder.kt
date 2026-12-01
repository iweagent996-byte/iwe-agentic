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
 * BotOrder — order #23 yang dikerjakan pasukan bot #22 sebagai
 * supplier internal (Tahap 3-4).
 *
 * Satu order berisi satu target, satu aksi, dan satu jumlah, lalu
 * [OrderSplitter] memecahnya menjadi [BotTask] per akun bot sesuai
 * cap Safety Engine. Dashboard #23 hanya boleh menampilkan
 * "selesai" ke pelanggan bila statusnya COMPLETED dan terverifikasi
 * — UNVERIFIED tidak pernah dijual sebagai sukses.
 *
 * Drip-feed: [perSessionQuantity] + [sessionIntervalHours] adalah
 * pengaturan JADWAL pengiriman order (berapa unit per sesi dan jeda
 * antar sesi), bukan delay di bot supplier luar — pasukan botnya
 * milik sendiri, jadi jadwal ini diatur dari dalam (blueprint Bab
 * Mesin Keamanan). Delay acak antar aksi tetap diatur Safety Engine.
 *
 * [pricePerUnitExample] adalah HARGA CONTOH (placeholder) per unit
 * saat order dibuat, BUKAN harga final — harga jual belum diputuskan
 * iwe. Jangan jadikan angka ini janji harga ke pelanggan.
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
    /** Unit per sesi drip-feed (default 50). */
    val perSessionQuantity: Int = 50,
    /** Interval antar sesi drip-feed (jam, default 6). */
    val sessionIntervalHours: Int = 6,
    /** Harga CONTOH per unit (Rp) saat order dibuat. Bukan harga final. */
    val pricePerUnitExample: Long = 0L,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    /** Estimasi biaya order (CONTOH, dari harga contoh per unit). */
    val estimatedCostExample: Long get() = quantity.toLong() * pricePerUnitExample

    /** Progres terverifikasi 0.0 - 1.0 (hanya dari COMPLETED). */
    val verifiedProgress: Float
        get() = if (quantity <= 0) 0f else completedVerified.toFloat() / quantity.toFloat()
}

enum class BotOrderStatus {
    PENDING,
    RUNNING,
    /** Sebagian unit terverifikasi, sisanya belum (menunggu sesi berikut). */
    PARTIAL,
    COMPLETED,
    UNVERIFIED,
    FAILED,
    /** Dana dikembalikan (proporsional unit yang belum terverifikasi). */
    REFUNDED
}
