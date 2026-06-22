package com.calmperson.rule_registry.rule_manager.impl.di

import com.calmperson.cellular_engine.rule.api.RuleBuilderFactory
import com.calmperson.rule_registry.rule_manager.api.RuleManager
import com.calmperson.rule_registry.rule_manager.impl.RuleManagerImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class RuleManagerModule {

    @Singleton
    @Provides
    fun provideRuleManager(ruleBuilderFactory: RuleBuilderFactory): RuleManager {
        return RuleManagerImpl(ruleBuilderFactory)
    }

}