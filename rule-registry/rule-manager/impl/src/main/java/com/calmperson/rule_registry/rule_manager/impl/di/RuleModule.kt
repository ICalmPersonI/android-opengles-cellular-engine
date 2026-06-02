package com.calmperson.rule_registry.rule_manager.impl.di

import com.calmperson.rule_registry.rule_manager.api.RuleManager
import com.calmperson.rule_registry.rule_manager.impl.RuleManagerImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class RuleModule {

    @Singleton
    @Provides
    fun provideRuleManager(): RuleManager {
        return RuleManagerImpl()
    }

}