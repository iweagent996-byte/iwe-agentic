package com.iwe.agentic.di

import com.iwe.agentic.automation.core.ActionPerformer
import com.iwe.agentic.automation.core.ScreenReader
import com.iwe.agentic.automation.core.UIElementFinder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Module untuk Dependency Injection Automation Engine
 */
@Module
@InstallIn(SingletonComponent::class)
object AutomationModule {

    @Provides
    @Singleton
    fun provideUIElementFinder(): UIElementFinder {
        return UIElementFinder()
    }

    @Provides
    @Singleton
    fun provideActionPerformer(elementFinder: UIElementFinder): ActionPerformer {
        return ActionPerformer(elementFinder)
    }

    @Provides
    @Singleton
    fun provideScreenReader(elementFinder: UIElementFinder): ScreenReader {
        return ScreenReader(elementFinder)
    }
}