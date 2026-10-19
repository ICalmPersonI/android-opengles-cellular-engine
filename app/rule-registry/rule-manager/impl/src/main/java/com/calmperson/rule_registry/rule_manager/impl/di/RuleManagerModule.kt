package com.calmperson.rule_registry.rule_manager.impl.di

import com.calmperson.cellular_engine.rule.api.serializer.RuleSerializer
import com.calmperson.rule_registry.rule_manager.api.RuleDao
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.rule_registry.rule_manager.impl.RuleMapperImpl
import com.calmperson.rule_registry.rule_manager.impl.RuleRepositoryImpl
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
    fun provideRuleRepository(ruleDao: RuleDao, ruleSerializer: RuleSerializer): RuleRepository {
        return RuleRepositoryImpl(ruleDao, RuleMapperImpl(ruleSerializer))
    }

}