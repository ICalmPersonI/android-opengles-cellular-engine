package com.calmperson.rule_registry.rule_manager.api

import com.calmperson.cellular_engine.rule.api.Rule
import kotlinx.coroutines.flow.Flow
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface RuleRepository {

    suspend fun put(rule: Rule)
    suspend fun get(id: Uuid): Rule?
    suspend fun observe(id: Uuid): Flow<Rule?>
    fun getAll(): Flow<List<Rule>>
    suspend fun isEmpty(): Boolean
    suspend fun delete(id: Uuid)

}