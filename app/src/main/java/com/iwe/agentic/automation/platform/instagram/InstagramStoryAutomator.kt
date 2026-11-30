package com.iwe.agentic.automation.platform.instagram

import com.iwe.agentic.automation.accessibility.ServiceManager
import com.iwe.agentic.automation.core.PlanExecutionResult
import com.iwe.agentic.automation.core.PlanExecutor
import com.iwe.agentic.automation.model.AutomationAction
import com.iwe.agentic.automation.model.ElementSelector
import com.iwe.agentic.automation.model.PlanStep
import com.iwe.agentic.automation.model.TaskPlan
import com.iwe.agentic.automation.model.VerificationRule
import com.iwe.agentic.automation.model.VerificationType
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Nilai-nilai Instagram yang BELUM TERVERIFIKASI.
 *
 * PERINGATAN — JANGAN DIANGGAP BENAR: semua selector dan teks bukti
 * di bawah ini adalah placeholder yang HARUS divalidasi Itik dengan
 * ScreenReader.dumpTree() di HP-nya, pada aplikasi Instagram yang
 * terpasang di HP itu, sebelum automator ini dipakai untuk posting
 * sungguhan. Bila nilai placeholder dipakai apa adanya, ResultVerifier
 * akan mengembalikan UNVERIFIED (bukan sukses palsu).
 */
object InstagramPlanConfig {
    /** Paket aplikasi Instagram. */
    const val PACKAGE_NAME = "com.instagram.android"

    /** Terverifikasi dari dumpTree 2026-11-30: content-description tombol buat Story di layar utama Instagram (desc='Buat', id='action_bar_left_button', di action_bar_buttons_container_left). */
    const val TODO_CREATE_STORY_CONTENT_DESC = "Buat"

    /** Terverifikasi dari dumpTree 2026-11-30: teks opsi 'CERITA' di menu buat (text='CERITA', id='cam_dest_story', di multi_destination_container). */
    const val TODO_STORY_OPTION_TEXT = "CERITA"

    /**
     * DIBATALKAN 2026-11-30: nilai "Selanjutnya" di sini SALAH untuk Story.
     * Itu tombol alur POSTINGAN/feed ("Postingan baru"), bukan Story — video
     * screen-record kedua Itik 2026-11-30 membuktikan editor Story TIDAK
     * punya tombol teks "Selanjutnya"; editor Story pakai tombol biru ">"
     * di kanan bawah, tanpa teks (lihat TODO_EDITOR_NEXT_ARROW).
     * Konstanta ini dipertahankan namanya agar tidak merusak pemakai lain,
     * tapi nilainya kembali TODO sampai ada selector yang terverifikasi.
     */
    const val TODO_NEXT_TEXT = "TODO_VALIDATE: Story tidak pakai tombol teks Selanjutnya"

    /**
     * TODO_VALIDATE: tombol biru ">" di kanan bawah editor Story (tanpa
     * teks) yang melanjutkan dari editor ke sheet "Bagikan".
     * Tidak muncul di dumpTree 2026-11-30 (dump hanya berisi layar kamera
     * dan Beranda; editor kemungkinan dirender Compose/TextureView dan
     * tidak terbaca Accessibility). Selector-nya (id / content-description /
     * koordinat) BELUM terverifikasi — JANGAN diisi dengan tebakan.
     */
    const val TODO_EDITOR_NEXT_ARROW = "TODO_VALIDATE: selector tombol \">\" editor Story"

    /** Terverifikasi dari video screen-record kedua Itik 2026-11-30: sheet "Bagikan" ("Cerita Anda" terpilih), tombol biru bawah bertuliskan "Bagikan". */
    const val TODO_SHARE_TEXT = "Bagikan"

    /**
     * TODO_VALIDATE: teks bukti sukses bahwa Story sudah dibagikan,
     * isi dari dumpTree SETELAH menekan Bagikan. Jangan diisi dengan
     * tebakan — ResultVerifier hanya akan menyatakan DONE bila teks
     * ini benar-benar muncul di layar.
     */
    const val TODO_SUCCESS_TEXT = "TODO_VALIDATE: teks bukti Story sudah dibagikan"
}

/**
 * InstagramStoryAutomator — contoh automator Instagram Story yang
 * memakai TaskPlan (Blueprint Tahap 1), bukan urutan klik hardcode
 * seperti TikTokAutomator saat ini.
 *
 * Peran kelas ini hanya DUA hal:
 * 1. [buildStoryPlan]: menyusun rencana (bisa ditampilkan dan
 *    di-approve dulu — Prinsip 1 dan 4).
 * 2. [postPhotoStory]: menjalankan rencana itu lewat PlanExecutor.
 *
 * STATUS: [isValidated] = false. Automator ini BELUM terbukti
 * berhasil di HP mana pun sampai Itik memvalidasi semua nilai
 * TODO di [InstagramPlanConfig] dan menjalankan tes di Android Studio.
 */
@Singleton
class InstagramStoryAutomator @Inject constructor(
    private val planExecutor: PlanExecutor,
    private val serviceManager: ServiceManager
) {

    /** Automator ini belum tervalidasi di perangkat nyata. */
    val isValidated: Boolean = false

    /**
     * Susun TaskPlan untuk posting satu foto ke Instagram Story.
     * Rencana ini belum dieksekusi — pemanggil bisa menampilkannya
     * dulu untuk approval sebelum memanggil [postPhotoStory].
     */
    fun buildStoryPlan(
        imagePath: String,
        caption: String,
        businessId: String,
        goalId: String = "",
        agentId: String = "agent_posting"
    ): TaskPlan {
        Timber.w("InstagramStoryAutomator: rencana dibuat dengan selector TODO yang belum tervalidasi")
        val planId = "ig-story-" + System.currentTimeMillis()
        return TaskPlan(
            id = planId,
            goalId = goalId,
            agentId = agentId,
            title = "Posting Instagram Story",
            platform = "instagram",
            steps = listOf(
                PlanStep(
                    id = planId + "-step-1",
                    order = 1,
                    toolId = "ui_instagram",
                    action = AutomationAction.OpenApp(InstagramPlanConfig.PACKAGE_NAME),
                    successRule = VerificationRule(VerificationType.PACKAGE_IN_FOREGROUND, InstagramPlanConfig.PACKAGE_NAME)
                ),
                PlanStep(
                    id = planId + "-step-2",
                    order = 2,
                    toolId = "ui_instagram",
                    action = AutomationAction.WaitForScreen(InstagramPlanConfig.PACKAGE_NAME, 5000),
                    successRule = VerificationRule(VerificationType.PACKAGE_IN_FOREGROUND, InstagramPlanConfig.PACKAGE_NAME)
                ),
                PlanStep(
                    id = planId + "-step-3",
                    order = 3,
                    toolId = "ui_instagram",
                    action = AutomationAction.Click(
                        selector = ElementSelector.ByContentDescription(InstagramPlanConfig.TODO_CREATE_STORY_CONTENT_DESC),
                        timeout = 5000
                    ),
                    successRule = VerificationRule(VerificationType.NO_PROOF)
                ),
                PlanStep(
                    id = planId + "-step-4",
                    order = 4,
                    toolId = "ui_instagram",
                    action = AutomationAction.Click(
                        selector = ElementSelector.ByText(InstagramPlanConfig.TODO_STORY_OPTION_TEXT),
                        timeout = 5000
                    ),
                    successRule = VerificationRule(VerificationType.NO_PROOF)
                ),
                PlanStep(
                    id = planId + "-step-5",
                    order = 5,
                    toolId = "ui_instagram",
                    action = AutomationAction.Wait(2000),
                    successRule = VerificationRule(VerificationType.NO_PROOF)
                ),
                // DIBLOKIR 2026-11-30: langkah ini BUKAN klik teks "Selanjutnya"
                // (itu alur Postingan/feed). Editor Story dilanjutkan dengan
                // tombol biru ">" tanpa teks (TODO_EDITOR_NEXT_ARROW), yang
                // selector-nya belum terverifikasi dari dump — jangan pakai
                // ClickAt dengan koordinat tebakan atau ByText/ById/
                // ByContentDescription tebakan. Sampai selector ">" itu
                // ditemukan, automator berhenti di sini (hanya Wait) dan
                // TIDAK bisa melanjutkan dari editor ke sheet "Bagikan".
                PlanStep(
                    id = planId + "-step-6",
                    order = 6,
                    toolId = "ui_instagram",
                    action = AutomationAction.Wait(2000),
                    successRule = VerificationRule(VerificationType.NO_PROOF)
                ),
                PlanStep(
                    id = planId + "-step-7",
                    order = 7,
                    toolId = "ui_instagram",
                    action = if (caption.isNotBlank()) {
                        AutomationAction.TypeText(
                            selector = ElementSelector.ByClass("android.widget.EditText"),
                            text = caption,
                            clearFirst = true,
                            timeout = 3000
                        )
                    } else {
                        AutomationAction.Wait(500)
                    },
                    successRule = VerificationRule(VerificationType.NO_PROOF)
                ),
                // Langkah 8: sheet "Bagikan" — tombol "Bagikan" terverifikasi
                // dari video screen-record kedua Itik 2026-11-30.
                PlanStep(
                    id = planId + "-step-8",
                    order = 8,
                    toolId = "ui_instagram",
                    action = AutomationAction.Click(
                        selector = ElementSelector.ByText(InstagramPlanConfig.TODO_SHARE_TEXT),
                        timeout = 5000
                    ),
                    successRule = VerificationRule(
                        VerificationType.SCREEN_TEXT_CONTAINS,
                        InstagramPlanConfig.TODO_SUCCESS_TEXT
                    )
                )
            )
        )
    }

    /**
     * Jalankan rencana posting Story. [imagePath] dicatat di rencana
     * untuk Tahap 5 (ContentTool); pemilihan foto dari galeri belum
     * diimplementasikan di Tahap 1 — lihat langkah 5 di [buildStoryPlan]
     * (masalah yang sama seperti TikTokAutomator langkah 5).
     */
    suspend fun postPhotoStory(
        imagePath: String,
        caption: String,
        businessId: String,
        onCheckpoint: suspend (PlanStep) -> Unit = {}
    ): PlanExecutionResult {
        if (!isValidated) {
            Timber.w("InstagramStoryAutomator: selector belum tervalidasi — hasil kemungkinan UNVERIFIED")
        }
        val plan = buildStoryPlan(imagePath, caption, businessId)
        return planExecutor.execute(
            plan = plan,
            getService = { serviceManager.getService() },
            onCheckpoint = onCheckpoint
        )
    }
}
