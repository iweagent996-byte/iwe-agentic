package com.iwe.agentic.automation.platform.tiktok

/**
 * Nilai-nilai TikTok yang BELUM TERVERIFIKASI (Tahap 1, #22).
 *
 * PERINGATAN — JANGAN DIANGGAP BENAR: semua selector dan teks bukti
 * di bawah ini adalah placeholder yang HARUS divalidasi iwe dengan
 * ScreenReader.dumpTree() di HP-nya, pada aplikasi TikTok yang
 * terpasang di HP itu, sebelum automator ini dipakai untuk follow /
 * like sungguhan — persis seperti validasi Stage 1 untuk Instagram.
 * Jangan diisi dengan tebakan koordinat, id, teks, atau
 * content-description. Bila nilai placeholder dipakai apa adanya,
 * [TikTokEngagementAutomator] menolak menjalankan rencana (FAILED),
 * dan ResultVerifier akan mengembalikan UNVERIFIED — bukan sukses
 * palsu.
 */
object TikTokPlanConfig {
    /** Paket aplikasi TikTok. */
    const val PACKAGE_NAME = "com.zhiliaoapp.musically"

    /**
     * TODO_VALIDATE: teks tombol Follow di halaman profil target.
     * Isi dari dumpTree SETELAH membuka profil target di HP iwe.
     * Perhatikan bahasa perangkat: teks bisa "Ikuti" (Indonesia)
     * atau "Follow" (Inggris) — pakai yang benar-benar muncul di dump.
     */
    const val TODO_FOLLOW_BUTTON_TEXT = "TODO_VALIDATE: teks tombol Follow di profil target"

    /**
     * TODO_VALIDATE: teks bukti bahwa follow sudah berhasil, yaitu
     * teks tombol setelah ditekan (biasanya berubah menjadi
     * "Mengikuti" / "Following"). Isi dari dumpTree SETELAH menekan
     * tombol Follow. ResultVerifier hanya menyatakan DONE bila teks
     * ini benar-benar muncul di layar.
     */
    const val TODO_FOLLOWING_PROOF_TEXT = "TODO_VALIDATE: teks bukti sudah mengikuti"

    /**
     * TODO_VALIDATE: content-description atau teks tombol Like di
     * halaman video target. Isi dari dumpTree di layar video.
     */
    const val TODO_LIKE_BUTTON_DESC = "TODO_VALIDATE: selector tombol Like di video target"

    /**
     * TODO_VALIDATE: bukti bahwa like sudah berhasil (misalnya
     * tombol Like berubah warna / terisi — bila ada teks atau
     * content-description yang berubah, isi dari dumpTree; bila
     * tidak ada teks bukti sama sekali, langkah like harus tetap
     * berstatus UNVERIFIED, bukan DONE).
     */
    const val TODO_LIKED_PROOF_TEXT = "TODO_VALIDATE: teks bukti video sudah di-like"

    /**
     * TODO_VALIDATE: cara membuka profil target (pencarian username
     * di TikTok). Selector kolom pencarian dan hasil pencarian harus
     * diambil dari dumpTree — jangan ditebak. Sampai selector ini
     * terisi, langkah "buka profil target" di rencana hanya berupa
     * Wait (diblokir, seperti langkah 6 Instagram Story di Stage 1).
     */
    const val TODO_OPEN_PROFILE = "TODO_VALIDATE: selector pencarian / buka profil target"
}
