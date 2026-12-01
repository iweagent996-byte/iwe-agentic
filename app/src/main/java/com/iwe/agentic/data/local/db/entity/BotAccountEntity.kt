package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.iwe.agentic.domain.model.BotAccount
import com.iwe.agentic.domain.model.BotAccountHealth
import com.iwe.agentic.domain.model.BotAccountPhase

/**
 * Entity akun bot (Tahap 0, blueprint Bab Data dan Siklus Hidup Akun).
 *
 * Fase dan status kesehatan disimpan sebagai String (nama enum)
 * supaya migrasi Room tetap sederhana dan data lama tetap bisa
 * dibaca bila enum bertambah. TIDAK ADA kolom password / email /
 * OTP di tabel ini — lihat [BotAccount].
 */
@Entity(tableName = "bot_accounts")
data class BotAccountEntity(
    @PrimaryKey
    val id: String,
    val username: String,
    val platform: String = "tiktok",
    val phase: String = BotAccountPhase.PREPARATION.name,
    val health: String = BotAccountHealth.HEALTHY.name,
    val followsToday: Int = 0,
    val followsThisHour: Int = 0,
    val likesToday: Int = 0,
    val likesThisHour: Int = 0,
    val hourWindowStart: Long = 0L,
    val dayWindowStart: Long = 0L,
    val lastActionAt: Long? = null,
    val warningCount: Int = 0,
    val cooldownUntil: Long? = null,
    val activeStartHour: Int = 9,
    val activeEndHour: Int = 21,
    val sessionsPerDay: Int = 2,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun toDomain(): BotAccount = BotAccount(
        id = id,
        username = username,
        platform = platform,
        phase = runCatching { BotAccountPhase.valueOf(phase) }
            .getOrDefault(BotAccountPhase.PREPARATION),
        health = runCatching { BotAccountHealth.valueOf(health) }
            .getOrDefault(BotAccountHealth.HEALTHY),
        followsToday = followsToday,
        followsThisHour = followsThisHour,
        likesToday = likesToday,
        likesThisHour = likesThisHour,
        hourWindowStart = hourWindowStart,
        dayWindowStart = dayWindowStart,
        lastActionAt = lastActionAt,
        warningCount = warningCount,
        cooldownUntil = cooldownUntil,
        activeStartHour = activeStartHour,
        activeEndHour = activeEndHour,
        sessionsPerDay = sessionsPerDay,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(account: BotAccount): BotAccountEntity = BotAccountEntity(
            id = account.id,
            username = account.username,
            platform = account.platform,
            phase = account.phase.name,
            health = account.health.name,
            followsToday = account.followsToday,
            followsThisHour = account.followsThisHour,
            likesToday = account.likesToday,
            likesThisHour = account.likesThisHour,
            hourWindowStart = account.hourWindowStart,
            dayWindowStart = account.dayWindowStart,
            lastActionAt = account.lastActionAt,
            warningCount = account.warningCount,
            cooldownUntil = account.cooldownUntil,
            activeStartHour = account.activeStartHour,
            activeEndHour = account.activeEndHour,
            sessionsPerDay = account.sessionsPerDay,
            createdAt = account.createdAt,
            updatedAt = account.updatedAt
        )
    }
}
