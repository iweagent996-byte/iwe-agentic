package com.iwe.agentic.automation.core

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Kill Switch total (blueprint Bab Arsitektur langkah 6).
 *
 * Satu tombol "STOP SEMUA" di layar Pasukan Bot yang menghentikan
 * semua rencana yang sedang berjalan: scheduler memeriksa switch
 * ini sebelum setiap aksi dan berhenti bila aktif. Switch ini
 * sengaja TIDAK mati sendiri — setelah ditekan, hanya iwe yang
 * bisa menyalakannya lagi secara manual (tombol "Lanjutkan").
 * Alasannya: bila sistem berhenti karena peringatan TikTok, ia
 * tidak boleh jalan lagi sendiri tanpa keputusan iwe.
 */
@Singleton
class KillSwitch @Inject constructor() {

    private val _stopped = MutableStateFlow(false)
    val stopped: StateFlow<Boolean> = _stopped.asStateFlow()

    /** Alasan terakhir switch ditekan (untuk laporan sesi). */
    @Volatile
    var stopReason: String? = null
        private set

    fun isStopped(): Boolean = _stopped.value

    /** Hentikan semua rencana. Dipanggil tombol UI atau detektor peringatan. */
    fun stopAll(reason: String) {
        stopReason = reason
        _stopped.value = true
        Timber.w("KillSwitch: STOP SEMUA — $reason")
    }

    /** Nyalakan lagi — hanya manual oleh iwe. */
    fun resume() {
        stopReason = null
        _stopped.value = false
        Timber.i("KillSwitch: dilanjutkan manual oleh iwe")
    }
}
