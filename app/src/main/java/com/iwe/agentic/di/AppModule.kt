package com.iwe.agentic.di

import android.content.Context
import androidx.room.Room
import com.iwe.agentic.data.local.db.AppDatabase
import com.iwe.agentic.data.local.db.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            // Tahap 1: migrasi resmi 1 -> 2, menggantikan
            // fallbackToDestructiveMigration() supaya data pengguna
            // (tugas, agen, bisnis, jadwal) tidak hilang saat update.
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    fun provideBusinessDao(database: AppDatabase): BusinessDao {
        return database.businessDao()
    }

    @Provides
    fun provideScheduleDao(database: AppDatabase): ScheduleDao {
        return database.scheduleDao()
    }

    @Provides
    fun provideAgentTaskDao(database: AppDatabase): AgentTaskDao {
        return database.agentTaskDao()
    }

    @Provides
    fun provideAgentDao(database: AppDatabase): AgentDao {
        return database.agentDao()
    }

    @Provides
    fun provideLicenseDao(database: AppDatabase): LicenseDao {
        return database.licenseDao()
    }
}
