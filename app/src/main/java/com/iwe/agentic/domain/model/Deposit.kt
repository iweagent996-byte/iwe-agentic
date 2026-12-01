package com.iwe.agentic.domain.model

/**
 * Deposit — saldo pelanggan dashboard #23 (v1, MANUAL).
 *
 * PENTING: sistem deposit di v1 ini HANYA pencatatan manual.
 * Tidak ada payment gateway, tidak ada API key, tidak ada
 * callback pembayaran otomatis. Alurnya: pelanggan transfer
 * manual di luar aplikasi, admin (iwe) memeriksa mutasi, lalu
 * menekan "Konfirmasi" di dashboard — barulah status berubah
 * dari PENDING menjadi CONFIRMED dan saldo bisa dipakai.
 * Deposit PENDING tidak pernah bisa dipakai untuk membuat order.
 */
data class Deposit(
    val id: String,
    /** Jumlah deposit (Rp). */
    val amount: Long,
    val status: DepositStatus = DepositStatus.PENDING,
    /** Catatan admin, mis. "Transfer BCA, a.n. ... — dicek manual". */
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    /** Epoch ms saat admin mengonfirmasi; null bila belum. */
    val confirmedAt: Long? = null
)

enum class DepositStatus {
    /** Menunggu konfirmasi manual admin. Belum bisa dipakai. */
    PENDING,

    /** Sudah dikonfirmasi manual admin. Bisa dipakai. */
    CONFIRMED,

    /** Ditolak admin (mis. transfer tidak ditemukan). */
    REJECTED
}
