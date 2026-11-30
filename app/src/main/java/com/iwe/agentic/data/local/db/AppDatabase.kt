package com.iwe.agentic.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.iwe.agentic.data.local.db.dao.*
import com.iwe.agentic.data.local.db.entity.*

@Database(
    entities = [
        BusinessEntity::class,
        ScheduleEntity::class,
        AgentTaskEntity::class,
        AgentEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun businessDao(): BusinessDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun agentTaskDao(): AgentTaskDao
    abstract fun agentDao(): AgentDao

    companion object {
        const val DATABASE_NAME = "iwe_agentic_db"
    }
}