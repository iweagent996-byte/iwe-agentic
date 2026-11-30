package com.iwe.agentic.data.local.db.dao

import androidx.room.*
import com.iwe.agentic.data.local.db.entity.ScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedules ORDER BY executionHour ASC, executionMinute ASC")
    fun getAllSchedules(): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules WHERE businessId = :businessId")
    fun getSchedulesByBusinessId(businessId: String): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedules WHERE id = :id")
    suspend fun getScheduleById(id: String): ScheduleEntity?

    @Query("SELECT * FROM schedules WHERE isActive = 1")
    fun getActiveSchedules(): Flow<List<ScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSchedule(schedule: ScheduleEntity)

    @Update
    suspend fun updateSchedule(schedule: ScheduleEntity)

    @Delete
    suspend fun deleteSchedule(schedule: ScheduleEntity)

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteScheduleById(id: String)

    @Query("UPDATE schedules SET isActive = :isActive WHERE id = :id")
    suspend fun updateScheduleActiveStatus(id: String, isActive: Boolean)

    @Query("UPDATE schedules SET lastExecutedAt = :timestamp WHERE id = :id")
    suspend fun updateLastExecutedAt(id: String, timestamp: Long)

    @Query("UPDATE schedules SET nextExecutionAt = :timestamp WHERE id = :id")
    suspend fun updateNextExecutionAt(id: String, timestamp: Long)
}