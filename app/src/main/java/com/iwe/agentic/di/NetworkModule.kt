package com.iwe.agentic.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Module untuk Dependency Injection Network
 *
 * TODO: Tambahkan Retrofit, OkHttpClient saat sudah dibuat
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // Akan ditambahkan saat network layer dibuat
    // @Provides
    // @Singleton
    // fun provideOkHttpClient(): OkHttpClient {
    //     return OkHttpClient.Builder()
    //         .addInterceptor(HttpLoggingInterceptor().apply {
    //             level = HttpLoggingInterceptor.Level.BODY
    //         })
    //         .build()
    // }
}