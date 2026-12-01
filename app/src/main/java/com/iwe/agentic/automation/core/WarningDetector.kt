package com.iwe.agentic.automation.core

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Satu pola teks peringatan TikTok yang dicari di layar.
 *
 * [substring] dicocokkan case-insensitive terhadap gabungan teks +
 * content-description di layar saat ini. [isCaptchaLike] menandai
 * pola yang berarti verifikasi identitas / CAPTCHA — bila pola ini
 * cocok, sistem HARUS berhenti dan menunggu iwe, dan TIDAK BOLEH
 * mencoba mengakali CAPTCHA dengan cara apa pun (blueprint Bab
 * Risiko: "Tidak mengakali captcha atau verifikasi identitas").
 */
data class WarningPattern(
    val id: String,
    val substring: String,
    val label: String,
    val isCaptchaLike: Boolean = false
)

/**
 * WarningDetector — deteksi teks peringatan TikTok di layar
 * (Tahap 2, menutup TODO di RunBotEngagementUseCase).
 *
 * PERINGATAN — POLA UMUM, TODO_VALIDATE: daftar pola bawaan di
 * [defaultPatterns] HANYA pola umum (kata-kata yang biasa muncul
 * di pesan pembatasan), BUKAN teks pasti dari TikTok. Teks pasti
 * hanya bisa diketahui dari dumpTree layar nyata di HP iwe saat
 * peringatan benar-benar muncul — dan teks itu berbeda-beda
 * tergantung bahasa perangkat dan jenis pembatasan. Karena itu:
 * 1. Pola ini hanya pemicu awal (tripwire). Setiap kecocokan
 *    HARUS dikonfirmasi iwe sebelum dianggap peringatan resmi.
 * 2. Bila pola cocok, akun langsung cooldown + turun fase + status
 *    WAITING_APPROVAL (aman dulu, tanya kemudian) — tapi TIDAK
 *    pernah otomatis menandai akun "diblokir permanen".
 * 3. Admin bisa menambah / mengubah pola lewat [customPatterns]
 *    setelah pola asli ditemukan di dump.
 * 4. Pola ini TIDAK menggantikan bukti sukses ResultVerifier.
 */
@Singleton
class WarningDetector @Inject constructor() {

    /** Pola tambahan dari iwe (mis. teks persis dari dump nyata). */
    @Volatile
    var customPatterns: List<WarningPattern> = emptyList()

    /**
     * Pola bawaan — POLA UMUM, TODO_VALIDATE. Jangan dianggap teks
     * resmi TikTok. Lihat dokumentasi kelas ini sebelum mengubah.
     */
    val defaultPatterns: List<WarningPattern> = listOf(
        WarningPattern("too-fast", "too fast", "Mengikuti / like terlalu cepat (pola umum, TODO_VALIDATE)"),
        WarningPattern("terlalu-cepat", "terlalu cepat", "Mengikuti / like terlalu cepat (pola umum, TODO_VALIDATE)"),
        WarningPattern("too-many", "too many", "Terlalu banyak aksi (pola umum, TODO_VALIDATE)"),
        WarningPattern("terlalu-banyak", "terlalu banyak", "Terlalu banyak aksi (pola umum, TODO_VALIDATE)"),
        WarningPattern("try-again", "try again later", "Diminta coba lagi nanti (pola umum, TODO_VALIDATE)"),
        WarningPattern("coba-lagi", "coba lagi nanti", "Diminta coba lagi nanti (pola umum, TODO_VALIDATE)"),
        WarningPattern("action-blocked", "action blocked", "Aksi diblokir (pola umum, TODO_VALIDATE)"),
        WarningPattern("tindakan-diblokir", "tindakan diblokir", "Aksi diblokir (pola umum, TODO_VALIDATE)"),
        WarningPattern("temporarily-blocked", "temporarily blocked", "Dibatasi sementara (pola umum, TODO_VALIDATE)"),
        WarningPattern("dibatasi-sementara", "dibatasi sementara", "Dibatasi sementara (pola umum, TODO_VALIDATE)"),
        WarningPattern("restricted", "restricted", "Akun dibatasi (pola umum, TODO_VALIDATE)"),
        WarningPattern("dibatasi", "dibatasi", "Akun dibatasi (pola umum, TODO_VALIDATE)"),
        WarningPattern("suspicious", "suspicious activity", "Aktivitas mencurigakan (pola umum, TODO_VALIDATE)"),
        WarningPattern("mencurigakan", "aktivitas mencurigakan", "Aktivitas mencurigakan (pola umum, TODO_VALIDATE)"),
        WarningPattern("verify-identity", "verify your identity", "Verifikasi identitas (pola umum, TODO_VALIDATE)", isCaptchaLike = true),
        WarningPattern("verifikasi-identitas", "verifikasi identitas", "Verifikasi identitas (pola umum, TODO_VALIDATE)", isCaptchaLike = true),
        WarningPattern("captcha", "captcha", "CAPTCHA terdeteksi (pola umum, TODO_VALIDATE)", isCaptchaLike = true),
        WarningPattern("suspended", "suspended", "Akun ditangguhkan (pola umum, TODO_VALIDATE)"),
        WarningPattern("ditangguhkan", "ditangguhkan", "Akun ditangguhkan (pola umum, TODO_VALIDATE)")
    )

    /** Semua pola yang aktif: bawaan + tambahan iwe. */
    fun allPatterns(): List<WarningPattern> = defaultPatterns + customPatterns

    /**
     * Cari pola peringatan di [screenText] (gabungan teks layar).
     * Mengembalikan pola pertama yang cocok, atau null bila tidak ada.
     * Pencocokan substring case-insensitive — sengaja longgar karena
     * teks pasti belum diketahui (TODO_VALIDATE).
     */
    fun detect(screenText: String): WarningPattern? {
        if (screenText.isBlank()) return null
        val lower = screenText.lowercase()
        return allPatterns().firstOrNull { pattern ->
            pattern.substring.lowercase() in lower
        }
    }

    /** Apakah [screenText] mengandung pola verifikasi / CAPTCHA. */
    fun isCaptchaLike(screenText: String): Boolean =
        detect(screenText)?.isCaptchaLike == true
}
