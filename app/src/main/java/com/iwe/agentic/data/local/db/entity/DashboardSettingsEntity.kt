package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.iwe.agentic.domain.model.DashboardSettings

/** Entity pengaturan dashboard #23 (satu baris, id = "default"). */
@Entity(tableName = "dashboard_settings")
data class DashboardSettingsEntity(
    @PrimaryKey
    val id: String = DashboardSettings.DEFAULT_ID,
    val storeName: String = "",
    val refillPolicy: String = "",
    val refundPolicy: String = "",
    val defaultPerSession: Int = 50,
    val defaultIntervalHours: Int = 6,
    val allowNewOrders: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): DashboardSettings = DashboardSettings(
        id = id,
        storeName = storeName,
        refillPolicy = refillPolicy,
        refundPolicy = refundPolicy,
        defaultPerSession = defaultPerSession,
        defaultIntervalHours = defaultIntervalHours,
        allowNewOrders = allowNewOrders,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(settings: DashboardSettings): DashboardSettingsEntity =
            DashboardSettingsEntity(
                id = settings.id,
                storeName = settings.storeName,
                refillPolicy = settings.refillPolicy,
                refundPolicy = settings.refundPolicy,
                defaultPerSession = settings.defaultPerSession,
                defaultIntervalHours = settings.defaultIntervalHours,
                allowNewOrders = settings.allowNewOrders,
                updatedAt = settings.updatedAt
            )
    }
}
