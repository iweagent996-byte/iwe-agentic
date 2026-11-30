package com.iwe.agentic.domain.repository

import com.iwe.agentic.domain.model.Schedule
import kotlinx.coroutines.flow.Flow

interface ScheduleRepository {
    fun getAllSchedules(): Flow<List<Schedule>>
    fun getSchedulesByBusinessId(businessId: String): Flow<List<Schedule>>
    fun getActiveSchedules(): Flow<List<Schedule>>
    suspend fun getScheduleById(id: String): Schedule?
    suspend fun insertSchedule(schedule: Schedule)
    suspend fun updateSchedule(schedule: Schedule)
    suspend fun deleteSchedule(id: String)
    suspend fun updateScheduleActiveStatus(id: String, isActive: Boolean)
    suspend fun updateLastExecutedAt(id: String, timestamp: Long)
    suspend fun updateNextExecutionAt(id: String, timestamp: Long)
}