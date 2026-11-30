package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agent_tasks")
data class AgentTaskEntity(
    @PrimaryKey
    val id: String,
    val scheduleId: String,
    val businessId: String,
    val taskType: String,
    val status: String,
    val errorMessage: String? = null,
    val startedAt: Long? = null,
    val completedAt: Long? = null,
    val result: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)