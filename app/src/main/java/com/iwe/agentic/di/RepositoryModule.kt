package com.iwe.agentic.di

import com.iwe.agentic.data.repository.AgentRepositoryImpl
import com.iwe.agentic.data.repository.BotAccountRepositoryImpl
import com.iwe.agentic.data.repository.BotOrderRepositoryImpl
import com.iwe.agentic.data.repository.BotTaskRepositoryImpl
import com.iwe.agentic.data.repository.BusinessRepositoryImpl
import com.iwe.agentic.data.repository.DashboardSettingsRepositoryImpl
import com.iwe.agentic.data.repository.DepositRepositoryImpl
import com.iwe.agentic.data.repository.LicenseRepositoryImpl
import com.iwe.agentic.data.repository.ServiceCatalogRepositoryImpl
import com.iwe.agentic.domain.repository.AgentRepository
import com.iwe.agentic.domain.repository.BotAccountRepository
import com.iwe.agentic.domain.repository.BotOrderRepository
import com.iwe.agentic.domain.repository.BotTaskRepository
import com.iwe.agentic.domain.repository.BusinessRepository
import com.iwe.agentic.domain.repository.DashboardSettingsRepository
import com.iwe.agentic.domain.repository.DepositRepository
import com.iwe.agentic.domain.repository.LicenseRepository
import com.iwe.agentic.domain.repository.ServiceCatalogRepository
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

    @Binds
    @Singleton
    abstract fun bindBotOrderRepository(
        impl: BotOrderRepositoryImpl
    ): BotOrderRepository

    @Binds
    @Singleton
    abstract fun bindBotTaskRepository(
        impl: BotTaskRepositoryImpl
    ): BotTaskRepository

    @Binds
    @Singleton
    abstract fun bindServiceCatalogRepository(
        impl: ServiceCatalogRepositoryImpl
    ): ServiceCatalogRepository

    @Binds
    @Singleton
    abstract fun bindDepositRepository(
        impl: DepositRepositoryImpl
    ): DepositRepository

    @Binds
    @Singleton
    abstract fun bindDashboardSettingsRepository(
        impl: DashboardSettingsRepositoryImpl
    ): DashboardSettingsRepository
}
