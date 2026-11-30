package com.iwe.agentic.automation.platform.tiktok

import com.iwe.agentic.automation.accessibility.ServiceManager
import com.iwe.agentic.automation.core.ActionPerformer
import com.iwe.agentic.automation.model.AutomationAction
import com.iwe.agentic.automation.model.AutomationResult
import com.iwe.agentic.automation.model.ElementSelector
import kotlinx.coroutines.delay
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * TikTokAutomator: Berisi urutan aksi (sequence) khusus untuk aplikasi TikTok.
 * Ini adalah "Skill" dari agent untuk platform TikTok.
 */
@Singleton
class TikTokAutomator @Inject constructor(
    private val actionPerformer: ActionPerformer,
    private val serviceManager: ServiceManager
) {

    /**
     * Fungsi untuk memposting foto ke TikTok Story
     */
    suspend fun postPhotoStory(imagePath: String, caption: String): AutomationResult<Unit> {
        Timber.d("🎬 Starting TikTok Story Post sequence...")

        // Helper lambda untuk mendapatkan service
        val getService = { serviceManager.getService() }

        try {
            // 1. Buka Aplikasi TikTok
            Timber.d("Step 1: Opening TikTok...")
            actionPerformer.execute(getService, AutomationAction.OpenApp("com.zhiliaoapp.musically"))
            delay(2000) // Tunggu aplikasi loading

            // 2. Pastikan kita di Home Screen TikTok
            Timber.d("Step 2: Waiting for Home Screen...")
            actionPerformer.execute(
                getService,
                AutomationAction.WaitForScreen("com.zhiliaoapp.musically", 5000)
            )

            // 3. Klik tombol '+' (Create) di tengah bawah
            // Catatan: Selector ini mungkin perlu disesuaikan dengan dumpTree nanti
            Timber.d("Step 3: Clicking Create button (+)...")
            val createResult = actionPerformer.execute(
                getService,
                AutomationAction.Click(
                    selector = ElementSelector.ByContentDescription("Buat", ignoreCase = true),
                    timeout = 5000
                )
            )

            if (createResult.isError) {
                // Fallback jika content desc tidak ketemu, coba cari dengan teks atau ID
                Timber.w("Fallback: Trying alternative selector for Create button")
                actionPerformer.execute(
                    getService,
                    AutomationAction.Click(
                        selector = ElementSelector.ById("com.zhiliaoapp.musically:id/aw2"), // Contoh ID, perlu validasi
                        timeout = 5000
                    )
                )
            }
            delay(1500)

            // 4. Pilih 'Foto' dari menu bawah (jika muncul pilihan Video/Foto)
            Timber.d("Step 4: Selecting Photo mode...")
            actionPerformer.execute(
                getService,
                AutomationAction.Click(
                    selector = ElementSelector.ByText("Foto", ignoreCase = true),
                    timeout = 3000
                )
            )
            delay(1000)

            // 5. Di sini seharusnya logika memilih gambar dari galeri
            // Untuk tes awal, kita asumsikan user sudah memilih gambar atau kita skip dulu
            // karena memilih gambar dari galeri Android butuh intent khusus atau navigasi kompleks
            Timber.d("Step 5: Image selection skipped for MVP (Manual selection assumed)")

            // 6. Klik 'Berikutnya'
            Timber.d("Step 6: Clicking Next...")
            actionPerformer.execute(
                getService,
                AutomationAction.Click(
                    selector = ElementSelector.ByText("Berikutnya", ignoreCase = true),
                    timeout = 5000
                )
            )
            delay(1500)

            // 7. Isi Caption
            if (caption.isNotBlank()) {
                Timber.d("Step 7: Typing caption...")
                actionPerformer.execute(
                    getService,
                    AutomationAction.TypeText(
                        selector = ElementSelector.ByClass("android.widget.EditText"),
                        text = caption,
                        clearFirst = true,
                        timeout = 3000
                    )
                )
                delay(500)
            }

            // 8. Klik 'Posting' / 'Kirim'
            Timber.d("Step 8: Clicking Post button...")
            actionPerformer.execute(
                getService,
                AutomationAction.Click(
                    selector = ElementSelector.ByText("Posting", ignoreCase = true),
                    timeout = 5000
                )
            )

            Timber.d("✅ TikTok Story Post sequence completed!")
            return AutomationResult.success(Unit, "Posted to TikTok Story")

        } catch (e: Exception) {
            Timber.e(e, "❌ Error in TikTok sequence")
            return AutomationResult.error("TikTok automation failed: ${e.message}")
        }
    }
}