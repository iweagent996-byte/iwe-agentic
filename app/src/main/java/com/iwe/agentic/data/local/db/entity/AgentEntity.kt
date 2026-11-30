package com.iwe.agentic.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agents")
data class AgentEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val type: String,
    val status: String,
    val currentTaskId: String? = null,
    val totalTasksCompleted: Int = 0,
    val totalTasksFailed: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)