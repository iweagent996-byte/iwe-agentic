package com.iwe.agentic.data.repository

import com.iwe.agentic.domain.TaskType
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository untuk Agent Task
 * TODO: Implementasi lengkap dengan Room database
 */
@Singleton
class AgentTaskRepositoryImpl @Inject constructor() {

    // Placeholder - akan diimplementasi saat database siap
    fun getTasks(): List<Any> = emptyList()

    fun addTask(taskType: TaskType, data: Map<String, String>) {
        // TODO: Save to database
    }
}