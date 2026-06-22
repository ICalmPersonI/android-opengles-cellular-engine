package com.calmperson.rule_registry.rule_manager.api

import com.calmperson.cellular_engine.rule.api.Rule
import kotlinx.coroutines.flow.Flow

interface RuleManager {

    fun add(rule: Rule)
    fun findByName(name: String): Rule?
    fun get(id: Long): Rule?
    fun getAll(): Flow<List<Rule>>

}