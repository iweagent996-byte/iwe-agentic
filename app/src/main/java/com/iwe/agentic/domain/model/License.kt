package com.iwe.agentic.domain.model

/**
 * Lisensi — fondasi MINIMAL untuk rencana penjualan IWE Agentic ke
 * pengguna lain (Tahap 1). Tidak ada backend dan tidak ada sistem
 * pembayaran di tahap ini.
 *
 * Mode default adalah OWNER (Itik sebagai pemilik aplikasi): semua
 * fitur terbuka dan tidak ada tanggal kedaluwarsa, supaya pemakaian
 * single-user yang sekarang tidak berubah sama sekali.
 *
 * PERINGATAN HARGA: nama paket (FREE_TRIAL, BASIC, PRO, AGENCY)
 * hanyalah nama — harga langganan BELUM diputuskan Itik dan TIDAK
 * disimpan di model ini. Jangan menambahkan harga di sini tanpa
 * keputusan Itik.
 */
data class License(
    val id: String,
    val ownerId: String,
    val mode: LicenseMode = LicenseMode.OWNER,
    val plan: LicensePlan = LicensePlan.OWNER,
    val activatedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long? = null,
    val deviceId: String? = null,
    val maxDevices: Int = 1,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val OWNER_ID = "owner"
    }

    /** Lisensi masih berlaku: mode OWNER selalu berlaku; mode lain
     *  berlaku bila belum ada tanggal kedaluwarsa atau belum lewat. */
    fun isActive(now: Long = System.currentTimeMillis()): Boolean {
        if (mode == LicenseMode.OWNER) return true
        return expiresAt == null || expiresAt > now
    }

    /** Mode OWNER mendapat akses penuh tanpa batas paket. */
    fun hasFullAccess(): Boolean = mode == LicenseMode.OWNER
}

enum class LicenseMode {
    /** Pemilik aplikasi (Itik). Akses penuh, tanpa kedaluwarsa. */
    OWNER,
    /** Masa percobaan gratis untuk pengguna baru. */
    TRIAL,
    /** Pengguna berbayar. */
    PAID
}

enum class LicensePlan {
    /** Bukan paket jualan — akses penuh pemilik. */
    OWNER,
    FREE_TRIAL,
    BASIC,
    PRO,
    AGENCY
}
