package com.calmperson.rule_registry.rule_manager.api

import com.calmperson.cellular_engine.rule.api.Rule
import kotlinx.coroutines.flow.Flow
import java.util.UUID

interface RuleManager {

    fun put(rule: Rule)
    fun findByName(name: String): Rule?
    fun get(id: UUID): Rule?
    fun getAll(): Flow<List<Rule>>

}