package com.iwe.agentic.domain.model

/**
 * DashboardSettings — pengaturan dashboard #23 yang BISA DIUBAH admin.
 *
 * Satu baris saja (id = "default"). Semua teks kebijakan di sini
 * adalah CONTOH awal yang wajib diubah iwe sebelum dashboard
 * dipakai pelanggan sungguhan — terutama kebijakan refill / refund,
 * karena TikTok bisa membersihkan followers hasil bot (blueprint
 * Bab Risiko). Jangan menjanjikan "100% aman" atau "garansi penuh"
 * di kebijakan mana pun.
 */
data class DashboardSettings(
    val id: String = DEFAULT_ID,
    val storeName: String = "IWE Agentic — Panel #23 (CONTOH)",
    /**
     * Kebijakan isi ulang (refill) bila followers/like hilang karena
     * pembersihan platform. Teks CONTOH — ubah sebelum dipakai.
     */
    val refillPolicy: String = "CONTOH: Refill gratis 1x dalam 7 hari bila jumlah " +
        "terverifikasi turun lebih dari 10% karena pembersihan platform. " +
        "Refill dihitung dari aksi COMPLETED terverifikasi, bukan dari " +
        "angka yang tidak terbukti (UNVERIFIED tidak diganti).",
    /**
     * Kebijakan pengembalian dana. Teks CONTOH — ubah sebelum dipakai.
     */
    val refundPolicy: String = "CONTOH: Dana kembali proporsional untuk unit yang " +
        "belum terverifikasi (COMPLETED terverifikasi tidak bisa " +
        "di-refund). Order yang sudah COMPLETED tidak bisa refund. " +
        "Deposit yang sudah dipakai order tidak bisa ditarik kembali.",
    /** Jumlah unit default per sesi drip-feed untuk order baru. */
    val defaultPerSession: Int = 50,
    /** Interval default antar sesi drip-feed (jam). */
    val defaultIntervalHours: Int = 6,
    /** Bila false, pelanggan baru tidak bisa membuat order. */
    val allowNewOrders: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val DEFAULT_ID = "default"
    }
}
