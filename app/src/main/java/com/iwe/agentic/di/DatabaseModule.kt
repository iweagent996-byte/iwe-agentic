package com.iwe.agentic.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Module untuk Dependency Injection Database
 *
 * TODO: Tambahkan AppDatabase saat sudah dibuat
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // Akan ditambahkan saat database dibuat
    // @Provides
    // @Singleton
    // fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
    //     return Room.databaseBuilder(
    //         context,
    //         AppDatabase::class.java,
    //         "iwe_agentic_db"
    //     ).build()
    // }
}