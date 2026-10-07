package com.calmperson.cellularautomaton

import com.calmperson.cellular_engine.rule.api.RuleFactory
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompilationResult
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompiler
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class AppDatabaseInitializer(
    private val ruleRepository: RuleRepository,
    private val ruleFactory: RuleFactory,
    private val ruleCompiler: RuleCompiler
) {

    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    fun init() = coroutineScope.launch {
        initRuleTable()
    }

    fun cancel() {
        coroutineScope.cancel()
    }

    @OptIn(ExperimentalUuidApi::class)
    private suspend fun initRuleTable() {
        if (!ruleRepository.isEmpty()) return

        BuiltinCellularAutomatonRules.entries.forEach { rule ->
            val source = rule.load()
            when (val result = ruleCompiler.compile(source)) {
                is RuleCompilationResult.Failure -> {
                    val rule = ruleFactory.createDraft(
                        id = Uuid.random(),
                        name = rule.ruleName,
                        source = source
                    )
                    ruleRepository.put(rule)
                }//throw IllegalStateException()
                is RuleCompilationResult.Success -> {
                    val rule = ruleFactory.createCommited(
                        id = Uuid.random(),
                        name = rule.ruleName,
                        source = source,
                        ruleDefinition = result.definition
                    )
                    ruleRepository.put(rule)
                }
            }
        }
    }

}