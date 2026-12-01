package com.iwe.agentic.domain.model

/**
 * BotAccount — satu akun pekerja TikTok di pasukan bot #22
 * (Blueprint Pasukan Bot TikTok #22, Bab Data dan Siklus Hidup Akun).
 *
 * PENTING — KREDENSIAL TIDAK DISIMPAN DI SINI: aplikasi ini TIDAK
 * menyimpan password, email login, atau OTP akun bot. Login dan
 * password dicatat iwe di Google Sheets inventarisnya sendiri,
 * di luar aplikasi. Yang disimpan di sini hanya username dan status
 * operasional akun — cukup untuk menjadwalkan dan membatasi kerja
 * bot, tanpa membuat database aplikasi menjadi gudang kredensial.
 *
 * Akun target yang mau digedein (misalnya worthit.nih, akun
 * affiliator TikTok Shop iwe) BUKAN BotAccount — itu [BotTarget]
 * / [BotOrder]. Akun bot adalah pekerjanya; akun target adalah
 * penerimanya. Jangan pernah memakai akun target sebagai akun bot.
 */
data class BotAccount(
    val id: String,
    val username: String,
    val platform: String = "tiktok",
    val phase: BotAccountPhase = BotAccountPhase.PREPARATION,
    val health: BotAccountHealth = BotAccountHealth.HEALTHY,
    val followsToday: Int = 0,
    val followsThisHour: Int = 0,
    val likesToday: Int = 0,
    val likesThisHour: Int = 0,
    /** Awal jendela jam berjalan (epoch ms), untuk reset cap per jam. */
    val hourWindowStart: Long = 0L,
    /** Awal jendela hari berjalan (epoch ms), untuk reset cap harian. */
    val dayWindowStart: Long = 0L,
    val lastActionAt: Long? = null,
    val warningCount: Int = 0,
    /** Epoch ms sampai kapan akun ini cooldown; null bila tidak cooldown. */
    val cooldownUntil: Long? = null,
    /** Jam aktif (0-23, WIB perangkat): bot hanya bekerja di jendela ini. */
    val activeStartHour: Int = 9,
    val activeEndHour: Int = 21,
    /** Jumlah sesi kerja per hari (blueprint: 2-3 sesi/hari). */
    val sessionsPerDay: Int = 2,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Fase hidup akun (blueprint Bab Siklus Hidup Akun).
 * Akun hanya naik fase bila fase sebelumnya bersih dari peringatan.
 */
enum class BotAccountPhase {
    /** Hari 0: profil dilengkapi manual, belum ada aksi otomatis. */
    PREPARATION,

    /** Hari 1-3: scroll, tonton video, like sangat sedikit. */
    WARMUP,

    /** Hari 4-7 tanpa peringatan: follow + like dalam cap rendah. */
    LIGHT,

    /** Setelah hari ke-7 tanpa peringatan: cap akun matang berlaku. */
    NORMAL
}

/** Status kesehatan akun (blueprint Bab Siklus Hidup Akun). */
enum class BotAccountHealth {
    /** Akun sehat, boleh bekerja sesuai fasenya. */
    HEALTHY,

    /** Pernah dibatasi TikTok; masuk cooldown minimal 24 jam. */
    WARNING,

    /** Dijeda (manual oleh iwe atau oleh jadwal). */
    RESTING,

    /** Diblokir / tidak bisa login; dikeluarkan dari pasukan. */
    INACTIVE
}

/** Jenis aksi engagement yang boleh dilakukan pasukan bot di v1. */
enum class BotActionType {
    FOLLOW,
    LIKE
    // Komen massal dan DM massal SENGAJA tidak ada di v1
    // (blueprint: risiko deteksinya paling tinggi).
}
