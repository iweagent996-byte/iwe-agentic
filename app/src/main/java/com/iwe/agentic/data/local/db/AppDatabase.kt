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
 * Versi 4 (Full #22 + #23): menambah tabel `bot_tasks`,
 * `service_catalog`, `deposits`, dan `dashboard_settings`, plus
 * kolom drip-feed / harga contoh di `bot_orders` — lewat
 * [MIGRATION_3_4], migrasi resmi Room, data lama tidak dihapus.
 * TIDAK ADA tabel kredensial: password/email akun bot tidak
 * disimpan di aplikasi (lihat BotAccount).
 */
@Database(
    entities = [
        BusinessEntity::class,
        ScheduleEntity::class,
        AgentTaskEntity::class,
        AgentEntity::class,
        LicenseEntity::class,
        BotAccountEntity::class,
        ActionLogEntity::class,
        WarningLogEntity::class,
        BotOrderEntity::class,
        BotTaskEntity::class,
        ServiceCatalogEntity::class,
        DepositEntity::class,
        DashboardSettingsEntity::class
    ],
    version = 4,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun businessDao(): BusinessDao
    abstract fun scheduleDao(): ScheduleDao
    abstract fun agentTaskDao(): AgentTaskDao
    abstract fun agentDao(): AgentDao
    abstract fun licenseDao(): LicenseDao
    abstract fun botAccountDao(): BotAccountDao
    abstract fun actionLogDao(): ActionLogDao
    abstract fun warningLogDao(): WarningLogDao
    abstract fun botOrderDao(): BotOrderDao
    abstract fun botTaskDao(): BotTaskDao
    abstract fun serviceCatalogDao(): ServiceCatalogDao
    abstract fun depositDao(): DepositDao
    abstract fun dashboardSettingsDao(): DashboardSettingsDao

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

        /**
         * Migrasi 2 -> 3 (Tahap 0-1, #22). Aman: hanya menambah
         * empat tabel baru. Tidak ada kolom/tabel yang dihapus.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bot_accounts` " +
                        "(`id` TEXT NOT NULL, `username` TEXT NOT NULL, " +
                        "`platform` TEXT NOT NULL, `phase` TEXT NOT NULL, " +
                        "`health` TEXT NOT NULL, `followsToday` INTEGER NOT NULL, " +
                        "`followsThisHour` INTEGER NOT NULL, `likesToday` INTEGER NOT NULL, " +
                        "`likesThisHour` INTEGER NOT NULL, `hourWindowStart` INTEGER NOT NULL, " +
                        "`dayWindowStart` INTEGER NOT NULL, `lastActionAt` INTEGER, " +
                        "`warningCount` INTEGER NOT NULL, `cooldownUntil` INTEGER, " +
                        "`activeStartHour` INTEGER NOT NULL, `activeEndHour` INTEGER NOT NULL, " +
                        "`sessionsPerDay` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, " +
                        "`updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bot_action_logs` " +
                        "(`id` TEXT NOT NULL, `botAccountId` TEXT NOT NULL, " +
                        "`botAccountUsername` TEXT NOT NULL, `action` TEXT NOT NULL, " +
                        "`target` TEXT NOT NULL, `result` TEXT NOT NULL, " +
                        "`evidenceText` TEXT, `reason` TEXT, " +
                        "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bot_warning_logs` " +
                        "(`id` TEXT NOT NULL, `botAccountId` TEXT NOT NULL, " +
                        "`botAccountUsername` TEXT NOT NULL, `message` TEXT NOT NULL, " +
                        "`cooldownUntilMs` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bot_orders` " +
                        "(`id` TEXT NOT NULL, `target` TEXT NOT NULL, " +
                        "`action` TEXT NOT NULL, `quantity` INTEGER NOT NULL, " +
                        "`completedVerified` INTEGER NOT NULL, `status` TEXT NOT NULL, " +
                        "`source` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, " +
                        "`updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        /**
         * Migrasi 3 -> 4 (Full #22 + #23). Aman: hanya menambah
         * empat tabel baru dan empat kolom baru di `bot_orders`
         * (dengan default untuk kolom NOT NULL). Tidak ada
         * kolom/tabel yang dihapus, data lama tidak hilang.
         * Perhatian saat tes di Android Studio: Room akan
         * menghasilkan `schemas/4.json` — commit file itu bila muncul.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `bot_tasks` " +
                        "(`id` TEXT NOT NULL, `orderId` TEXT NOT NULL, " +
                        "`botAccountId` TEXT NOT NULL, `botAccountUsername` TEXT NOT NULL, " +
                        "`target` TEXT NOT NULL, `action` TEXT NOT NULL, " +
                        "`quantity` INTEGER NOT NULL, `completedVerified` INTEGER NOT NULL, " +
                        "`status` TEXT NOT NULL, `checkpointStepId` TEXT, " +
                        "`sessionIndex` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, " +
                        "`updatedAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `service_catalog` " +
                        "(`id` TEXT NOT NULL, `platform` TEXT NOT NULL, " +
                        "`action` TEXT NOT NULL, `name` TEXT NOT NULL, " +
                        "`description` TEXT NOT NULL, `pricePerUnitExample` INTEGER NOT NULL, " +
                        "`minQuantity` INTEGER NOT NULL, `maxQuantity` INTEGER NOT NULL, " +
                        "`defaultPerSession` INTEGER NOT NULL, " +
                        "`defaultIntervalHours` INTEGER NOT NULL, `active` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `deposits` " +
                        "(`id` TEXT NOT NULL, `amount` INTEGER NOT NULL, " +
                        "`status` TEXT NOT NULL, `note` TEXT NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, `confirmedAt` INTEGER, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `dashboard_settings` " +
                        "(`id` TEXT NOT NULL, `storeName` TEXT NOT NULL, " +
                        "`refillPolicy` TEXT NOT NULL, `refundPolicy` TEXT NOT NULL, " +
                        "`defaultPerSession` INTEGER NOT NULL, " +
                        "`defaultIntervalHours` INTEGER NOT NULL, " +
                        "`allowNewOrders` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "ALTER TABLE bot_orders ADD COLUMN perSessionQuantity INTEGER NOT NULL DEFAULT 50"
                )
                db.execSQL(
                    "ALTER TABLE bot_orders ADD COLUMN sessionIntervalHours INTEGER NOT NULL DEFAULT 6"
                )
                db.execSQL(
                    "ALTER TABLE bot_orders ADD COLUMN pricePerUnitExample INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE bot_orders ADD COLUMN notes TEXT NOT NULL DEFAULT ''"
                )
            }
        }
    }
}
