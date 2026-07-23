package com.calmperson.rule_registry.rule_manager.api

import com.calmperson.cellular_engine.rule.api.Rule
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface RuleRepository {

    suspend fun put(rule: Rule)
    suspend fun findByName(name: String): Rule?
    @OptIn(ExperimentalUuidApi::class)
    suspend fun get(id: Uuid): Rule?
    fun getAll(): Flow<List<Rule>>
    suspend fun isEmpty(): Boolean

}