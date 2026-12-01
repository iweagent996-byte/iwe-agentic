package com.iwe.agentic

import com.iwe.agentic.automation.core.WarningDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test WarningDetector. Murni logika — tanpa Android.
 * Pola yang dites adalah pola UMUM (TODO_VALIDATE), bukan teks
 * resmi TikTok: tes ini hanya membuktikan mekanismenya jalan.
 */
class WarningDetectorTest {

    private val detector = WarningDetector()

    @Test
    fun `teks terlalu cepat terdeteksi`() {
        val pattern = detector.detect("You are following too fast. Please try again later.")
        assertTrue(pattern != null)
        assertEquals("too-fast", pattern!!.id)
    }

    @Test
    fun `teks Indonesia terlalu cepat terdeteksi`() {
        val pattern = detector.detect("Kamu mengikuti terlalu cepat, coba lagi nanti")
        assertTrue(pattern != null)
    }

    @Test
    fun `teks biasa tidak terdeteksi`() {
        assertNull(detector.detect("Halo, apa kabar? Video ini bagus sekali."))
        assertNull(detector.detect(""))
    }

    @Test
    fun `captcha terdeteksi sebagai pola captcha`() {
        assertTrue(detector.isCaptchaLike("Please complete the captcha to continue"))
        assertFalse(detector.isCaptchaLike("Video ini bagus sekali"))
    }

    @Test
    fun `pola tambahan dari iwe ikut dipakai`() {
        detector.customPatterns = listOf(
            com.iwe.agentic.automation.core.WarningPattern(
                id = "custom-1",
                substring = "verifikasi wajah",
                label = "Teks persis dari dump nyata (contoh)"
            )
        )
        val pattern = detector.detect("Silakan verifikasi wajah anda untuk melanjutkan.")
        assertEquals("custom-1", pattern?.id)
    }
}
