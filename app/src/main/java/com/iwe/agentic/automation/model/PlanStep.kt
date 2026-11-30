package com.iwe.agentic.automation.model

/**
 * PlanStep — satu langkah di dalam TaskPlan (Blueprint Kelebihan 1).
 *
 * Setiap langkah menyatakan tool yang dipakai, aksi yang dijalankan,
 * kondisi suksesnya ([successRule]), dan batas percobaan ulangnya
 * ([maxRetry], maksimal 3 kali sesuai Blueprint Bab 8 — retry tanpa
 * henti menguras baterai dan berisiko memicu pembatasan akun).
 *
 * [onUnverified] menyatakan apa yang dilakukan bila langkah belum
 * terverifikasi setelah semua percobaan, misalnya
 * "check_then_retry" (periksa dulu apakah postingan sebenarnya sudah
 * terbit, baru coba lagi — mencegah postingan ganda).
 */
data class PlanStep(
    val id: String,
    val order: Int,
    val toolId: String,
    val action: AutomationAction,
    val successRule: VerificationRule,
    val maxRetry: Int = 3,
    val onUnverified: String = "check_then_retry"
) {
    init {
        require(maxRetry >= 1) { "maxRetry minimal 1" }
    }
}

/**
 * Aturan bukti sukses untuk satu langkah (Blueprint Bab 5).
 *
 * Nilai [value] adalah teks/ID/paket yang harus ditemukan di layar
 * oleh ResultVerifier. Contoh di blueprint bersifat ilustratif dan
 * HARUS disesuaikan dengan teks aktual di aplikasi target saat
 * implementasi, per platform dan per bahasa perangkat.
 */
data class VerificationRule(
    val type: VerificationType,
    val value: String = "",
    val timeoutMs: Long = 5000
)

enum class VerificationType {
    /** Teks [VerificationRule.value] muncul di layar (teks atau content-description). */
    SCREEN_TEXT_CONTAINS,

    /** Elemen dengan resource-id [VerificationRule.value] terlihat di layar. */
    ELEMENT_BY_ID_VISIBLE,

    /** Aplikasi [VerificationRule.value] sedang di foreground. */
    PACKAGE_IN_FOREGROUND,

    /**
     * Tidak ada bukti layar yang didefinisikan untuk langkah ini.
     * Hanya untuk langkah navigasi perantara. Langkah seperti ini
     * dicatat sebagai "dijalankan tanpa bukti" dan TIDAK PERNAH
     * membuat rencana berstatus DONE sendirian — status DONE hanya
     * bila langkah terakhir terverifikasi (lihat PlanExecutor).
     */
    NO_PROOF
}
