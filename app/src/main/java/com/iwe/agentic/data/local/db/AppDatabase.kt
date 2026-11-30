package com.iwe.agentic.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.iwe.agentic.data.local.db.dao.*
import com.iwe.agentic.data.local.db.entity.*

/**
 * Database Room IWE Agentic.
 *
 * Versi 2 (Tahap 1): menambah tabel `licenses` dan kolom
 * `checkpointStepId` (agent_tasks), `allowedTools` dan `systemPrompt`
 * (agents) lewat [MIGRATION_1_2] — migrasi resmi Room, data lama
 * tidak dihapus. Perhatian: AppModule sebelumnya memakai
 * `.fallbackToDestructiveMigration()`; Tahap 1 menggantinya dengan
 * `.addMigrations(MIGRATION_1_2)` supaya data pengguna selamat saat
 * update aplikasi.
 */
@Database(
    entities = [
        BusinessEntity::class,
        ScheduleEntity::class,
        AgentTaskEntity::class,
        AgentEntity::class,
        LicenseEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun businessDao(): BusinessDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun agentTaskDao(): AgentTaskDao
    abstract fun agentDao(): AgentDao
    abstract fun licenseDao(): LicenseDao

    companion object {
        const val DATABASE_NAME = "iwe_agentic_db"

        /**
         * Migrasi 1 -> 2 (Tahap 1). Aman: hanya menambah kolom
         * (dengan default untuk kolom NOT NULL) dan satu tabel baru.
         * Tidak ada kolom/tabel yang dihapus.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE agent_tasks ADD COLUMN checkpointStepId TEXT")
                db.execSQL("ALTER TABLE agents ADD COLUMN allowedTools TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE agents ADD COLUMN systemPrompt TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `licenses` " +
                        "(`id` TEXT NOT NULL, `ownerId` TEXT NOT NULL, " +
                        "`mode` TEXT NOT NULL, `plan` TEXT NOT NULL, " +
                        "`activatedAt` INTEGER NOT NULL, `expiresAt` INTEGER, " +
                        "`deviceId` TEXT, `maxDevices` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }
    }
}
