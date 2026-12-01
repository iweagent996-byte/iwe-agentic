package com.iwe.agentic.di

import com.iwe.agentic.data.repository.AgentRepositoryImpl
import com.iwe.agentic.data.repository.BotAccountRepositoryImpl
import com.iwe.agentic.data.repository.BusinessRepositoryImpl
import com.iwe.agentic.data.repository.LicenseRepositoryImpl
import com.iwe.agentic.domain.repository.AgentRepository
import com.iwe.agentic.domain.repository.BotAccountRepository
import com.iwe.agentic.domain.repository.BusinessRepository
import com.iwe.agentic.domain.repository.LicenseRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Module untuk Dependency Injection Repository
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAgentRepository(
        impl: AgentRepositoryImpl
    ): AgentRepository

    @Binds
    @Singleton
    abstract fun bindBusinessRepository(
        impl: BusinessRepositoryImpl
    ): BusinessRepository

    @Binds
    @Singleton
    abstract fun bindLicenseRepository(
        impl: LicenseRepositoryImpl
    ): LicenseRepository

    @Binds
    @Singleton
    abstract fun bindBotAccountRepository(
        impl: BotAccountRepositoryImpl
    ): BotAccountRepository
}
