package com.calmperson.rule_registry.rule_manager.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.rule_registry.rule_manager.api.RuleDao
import com.calmperson.rule_registry.rule_manager.api.RuleMapper
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class RuleRepositoryImpl(
    private val dao: RuleDao,
    private val mapper: RuleMapper
) : RuleRepository {

    private val rules = dao.getAll()

    override suspend fun put(rule: Rule) {
        dao.insertAll(mapper.toEntity(rule))
    }

    override suspend fun get(id: Uuid): Rule? = dao.findById(id.toString()).first()?.let(mapper::toRule)

    override suspend fun observe(id: Uuid): Flow<Rule?> = dao.findById(id.toString()).map { entity -> entity?.let(mapper::toRule) }

    override fun getAll(): Flow<List<Rule>> = rules.map { entities -> entities.map(mapper::toRule) }

    override suspend fun isEmpty(): Boolean = dao.getCount() == 0

    override suspend fun delete(id: Uuid) {
        dao.deleteById(id.toString())
    }

}