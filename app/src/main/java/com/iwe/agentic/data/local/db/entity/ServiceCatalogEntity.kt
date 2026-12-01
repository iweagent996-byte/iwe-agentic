package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.iwe.agentic.domain.model.BotActionType
import com.iwe.agentic.domain.model.ServiceCatalogItem

/**
 * Entity katalog layanan #23. Harga di sini CONTOH (placeholder)
 * — lihat [ServiceCatalogItem]. Bisa diubah admin.
 */
@Entity(tableName = "service_catalog")
data class ServiceCatalogEntity(
    @PrimaryKey
    val id: String,
    val platform: String = "tiktok",
    val action: String = BotActionType.FOLLOW.name,
    val name: String,
    val description: String = "",
    val pricePerUnitExample: Long = 0L,
    val minQuantity: Int = 10,
    val maxQuantity: Int = 1000,
    val defaultPerSession: Int = 50,
    val defaultIntervalHours: Int = 6,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): ServiceCatalogItem = ServiceCatalogItem(
        id = id,
        platform = platform,
        action = runCatching { BotActionType.valueOf(action) }
            .getOrDefault(BotActionType.FOLLOW),
        name = name,
        description = description,
        pricePerUnitExample = pricePerUnitExample,
        minQuantity = minQuantity,
        maxQuantity = maxQuantity,
        defaultPerSession = defaultPerSession,
        defaultIntervalHours = defaultIntervalHours,
        active = active,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(item: ServiceCatalogItem): ServiceCatalogEntity =
            ServiceCatalogEntity(
                id = item.id,
                platform = item.platform,
                action = item.action.name,
                name = item.name,
                description = item.description,
                pricePerUnitExample = item.pricePerUnitExample,
                minQuantity = item.minQuantity,
                maxQuantity = item.maxQuantity,
                defaultPerSession = item.defaultPerSession,
                defaultIntervalHours = item.defaultIntervalHours,
                active = item.active,
                createdAt = item.createdAt
            )
    }
}
