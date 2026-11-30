package com.iwe.agentic.automation.core

import android.accessibilityservice.AccessibilityService
import com.iwe.agentic.automation.model.VerificationRule
import com.iwe.agentic.automation.model.VerificationType
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Hasil verifikasi satu langkah (Blueprint Bab 5).
 *
 * Sengaja dibedakan dari status tugas: tugas bisa berstatus
 * UNVERIFIED justru karena hasil langkahnya belum terbukti.
 */
sealed class VerificationOutcome {
    /** Bukti sukses ditemukan di layar; [evidenceText] adalah teks elemen yang cocok. */
    data class Verified(val evidenceText: String) : VerificationOutcome()

    /** Bukti sukses tidak ditemukan. Bukan berarti aksi gagal — bisa jadi
     *  aksi berhasil tetapi teks buktinya salah, atau layar belum berubah. */
    data class Unverified(val reason: String, val evidenceText: String? = null) : VerificationOutcome()

    /** Verifikasi tidak bisa dilakukan sama sekali (misalnya service tidak tersedia). */
    data class Failed(val reason: String) : VerificationOutcome()
}

/**
 * ResultVerifier — memeriksa bukti sukses di layar setelah
 * ActionPerformer menjalankan aksi (Blueprint Kelebihan 5, Prinsip 3:
 * tidak ada klaim sukses tanpa verifikasi).
 *
 * Membaca layar lewat [ScreenReader] dan mencocokkannya dengan
 * [VerificationRule] dari PlanStep. Tidak pernah men-tap layar.
 */
@Singleton
class ResultVerifier @Inject constructor(
    private val screenReader: ScreenReader
) {

    /**
     * Verifikasi satu aturan bukti terhadap layar saat ini.
     */
    fun verify(
        getService: () -> AccessibilityService?,
        rule: VerificationRule
    ): VerificationOutcome {
        if (rule.type == VerificationType.NO_PROOF) {
            return VerificationOutcome.Unverified(
                "Langkah ini tidak punya aturan bukti sukses (NO_PROOF)"
            )
        }

        val screen = screenReader.readCurrentScreen(getService)
        if (screen == ScreenState.Empty) {
            return VerificationOutcome.Failed(
                "Tidak bisa membaca layar: AccessibilityService tidak tersedia atau tidak ada root node"
            )
        }

        return when (rule.type) {
            VerificationType.SCREEN_TEXT_CONTAINS -> {
                val element = screen.findElementByText(rule.value)
                if (element != null) {
                    VerificationOutcome.Verified(element.displayText)
                } else {
                    VerificationOutcome.Unverified(
                        "Teks bukti tidak ditemukan di layar"
                    )
                }
            }
            VerificationType.ELEMENT_BY_ID_VISIBLE -> {
                val element = screen.findElementById(rule.value)
                if (element != null) {
                    VerificationOutcome.Verified(element.displayText)
                } else {
                    VerificationOutcome.Unverified(
                        "Elemen tidak ditemukan di layar"
                    )
                }
            }
            VerificationType.PACKAGE_IN_FOREGROUND -> {
                if (screen.packageName == rule.value) {
                    VerificationOutcome.Verified(screen.packageName)
                } else {
                    VerificationOutcome.Unverified(
                        "Paket di foreground bukan paket yang diharapkan"
                    )
                }
            }
            VerificationType.NO_PROOF -> VerificationOutcome.Unverified(
                "Langkah ini tidak punya aturan bukti sukses (NO_PROOF)"
            )
        }
    }

    /**
     * Pemeriksaan ulang sebelum retry (Blueprint Bab 6 langkah 7):
     * sebelum mencoba lagi, periksa dulu apakah postingan sebenarnya
     * sudah terbit — mencegah postingan ganda.
     */
    fun checkAlreadyPublished(
        getService: () -> AccessibilityService?,
        rule: VerificationRule
    ): Boolean {
        val outcome = verify(getService, rule)
        if (outcome is VerificationOutcome.Verified) {
            Timber.d("ResultVerifier: sudah terbit")
            return true
        }
        return false
    }
}
