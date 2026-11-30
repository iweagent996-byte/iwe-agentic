package com.iwe.agentic.domain.model

data class AgentTask(
    val id: String,
    val scheduleId: String,
    val businessId: String,
    val taskType: TaskType,
    val status: TaskStatus = TaskStatus.PENDING,
    val errorMessage: String? = null,
    val startedAt: Long? = null,
    val completedAt: Long? = null,
    val result: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class TaskStatus {
    PENDING,
    RUNNING,
    COMPLETED,
    FAILED,
    CANCELLED
}