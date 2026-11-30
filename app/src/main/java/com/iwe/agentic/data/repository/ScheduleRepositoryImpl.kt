package com.iwe.agentic.data.repository

import com.iwe.agentic.data.local.db.dao.ScheduleDao
import com.iwe.agentic.data.local.db.entity.ScheduleEntity
import com.iwe.agentic.domain.model.*
import com.iwe.agentic.domain.repository.ScheduleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ScheduleRepositoryImpl @Inject constructor(
    private val scheduleDao: ScheduleDao
) : ScheduleRepository {

    override fun getAllSchedules(): Flow<List<Schedule>> {
        return scheduleDao.getAllSchedules().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getSchedulesByBusinessId(businessId: String): Flow<List<Schedule>> {
        return scheduleDao.getSchedulesByBusinessId(businessId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getActiveSchedules(): Flow<List<Schedule>> {
        return scheduleDao.getActiveSchedules().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getScheduleById(id: String): Schedule? {
        return scheduleDao.getScheduleById(id)?.toDomain()
    }

    override suspend fun insertSchedule(schedule: Schedule) {
        scheduleDao.insertSchedule(schedule.toEntity())
    }

    override suspend fun updateSchedule(schedule: Schedule) {
        scheduleDao.updateSchedule(schedule.toEntity())
    }

    override suspend fun deleteSchedule(id: String) {
        scheduleDao.deleteScheduleById(id)
    }

    override suspend fun updateScheduleActiveStatus(id: String, isActive: Boolean) {
        scheduleDao.updateScheduleActiveStatus(id, isActive)
    }

    override suspend fun updateLastExecutedAt(id: String, timestamp: Long) {
        scheduleDao.updateLastExecutedAt(id, timestamp)
    }

    override suspend fun updateNextExecutionAt(id: String, timestamp: Long) {
        scheduleDao.updateNextExecutionAt(id, timestamp)
    }

    // Mapper functions
    private fun ScheduleEntity.toDomain(): Schedule {
        return Schedule(
            id = id,
            businessId = businessId,
            taskType = TaskType.valueOf(taskType),
            executionHour = executionHour,
            executionMinute = executionMinute,
            platform = Platform.valueOf(platform),
            targetAccount = targetAccount,
            isActive = isActive,
            lastExecutedAt = lastExecutedAt,
            nextExecutionAt = nextExecutionAt,
            config = try {
                // Parse JSON config here (simplified for now)
                ScheduleConfig()
            } catch (e: Exception) {
                ScheduleConfig()
            },
            createdAt = createdAt
        )
    }

    private fun Schedule.toEntity(): ScheduleEntity {
        return ScheduleEntity(
            id = id,
            businessId = businessId,
            taskType = taskType.name,
            executionHour = executionHour,
            executionMinute = executionMinute,
            platform = platform.name,
            targetAccount = targetAccount,
            isActive = isActive,
            lastExecutedAt = lastExecutedAt,
            nextExecutionAt = nextExecutionAt,
            config = "{}", // Serialize config to JSON
            createdAt = createdAt
        )
    }
}