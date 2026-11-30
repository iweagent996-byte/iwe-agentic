package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey
    val id: String,
    val businessId: String,
    val taskType: String,
    val executionHour: Int,
    val executionMinute: Int,
    val platform: String,
    val targetAccount: String? = null,
    val isActive: Boolean = true,
    val lastExecutedAt: Long? = null,
    val nextExecutionAt: Long? = null,
    val config: String = "{}", // JSON
    val createdAt: Long = System.currentTimeMillis()
)