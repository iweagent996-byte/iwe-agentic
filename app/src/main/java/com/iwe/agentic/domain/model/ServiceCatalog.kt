package com.iwe.agentic.domain.model

/**
 * ServiceCatalogItem — satu layanan yang dijual di dashboard #23.
 *
 * PERINGATAN HARGA: [pricePerUnitExample] adalah HARGA CONTOH
 * (placeholder) dalam Rupiah per unit, BUKAN harga final. Iwe
 * belum memutuskan harga jual — semua harga di katalog ini bisa
 * diubah admin di layar Pengaturan dashboard dan tidak boleh
 * disajikan ke pelanggan sebagai harga resmi sebelum iwe
 * menetapkannya. Jangan jadikan angka contoh ini sebagai janji
 * harga di materi penjualan mana pun.
 *
 * v1: TikTok saja, follow + like saja (blueprint #22).
 * Komen massal dan DM massal SENGAJA tidak ada di katalog ini.
 */
data class ServiceCatalogItem(
    val id: String,
    val platform: String = "tiktok",
    val action: BotActionType,
    /** Nama layanan, mis. "Follow TikTok". */
    val name: String,
    val description: String = "",
    /** Harga CONTOH per unit (Rp). Bisa diubah admin. Bukan harga final. */
    val pricePerUnitExample: Long = 0L,
    val minQuantity: Int = 10,
    val maxQuantity: Int = 1000,
    /** Jumlah unit default per sesi drip-feed. */
    val defaultPerSession: Int = 50,
    /** Interval default antar sesi drip-feed (jam). */
    val defaultIntervalHours: Int = 6,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        /**
         * Katalog awal (CONTOH). Dipakai Dashboard23ViewModel hanya
         * bila tabel katalog masih kosong. Harga di sini CONTOH
         * belaka — ubah di Pengaturan sebelum dipakai jualan.
         */
        fun defaultCatalog(): List<ServiceCatalogItem> = listOf(
            ServiceCatalogItem(
                id = "svc-tiktok-follow",
                action = BotActionType.FOLLOW,
                name = "Follow TikTok (CONTOH)",
                description = "Followers TikTok dari pasukan bot internal. " +
                    "Dikirim bertahap (drip-feed) sesuai cap Safety Engine.",
                pricePerUnitExample = 150L,
                minQuantity = 10,
                maxQuantity = 1000,
                defaultPerSession = 50,
                defaultIntervalHours = 6
            ),
            ServiceCatalogItem(
                id = "svc-tiktok-like",
                action = BotActionType.LIKE,
                name = "Like TikTok (CONTOH)",
                description = "Like video TikTok dari pasukan bot internal, " +
                    "dikirim bertahap (drip-feed).",
                pricePerUnitExample = 50L,
                minQuantity = 10,
                maxQuantity = 1000,
                defaultPerSession = 50,
                defaultIntervalHours = 6
            )
        )
    }
}
