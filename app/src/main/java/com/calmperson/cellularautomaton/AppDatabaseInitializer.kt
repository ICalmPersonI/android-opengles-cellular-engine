package com.calmperson.cellularautomaton

import com.calmperson.cellular_engine.rule.api.RuleFactory
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompilationResult
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompiler
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.simulation.api.SimulationFactory
import com.calmperson.simulation.api.data.SimulationRepository
import com.calmperson.spatial_grid.api.SpatialGridContent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class AppDatabaseInitializer(
    private val simulationFactory: SimulationFactory,
    private val ruleRepository: RuleRepository,
    private val simulationRepository: SimulationRepository,
    private val ruleFactory: RuleFactory,
    private val ruleCompiler: RuleCompiler
) {

    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    fun init() = coroutineScope.launch {
        initRuleTable()
        initSimulationTable()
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
                is RuleCompilationResult.Failure -> throw IllegalStateException()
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

    @OptIn(ExperimentalUuidApi::class)
    private suspend fun initSimulationTable() {
        if (!simulationRepository.isEmpty()) return

        val sim1 = simulationFactory.create(
            name = "Simulation №1",
            width = 4096, height = 4096,
            ruleId = ruleRepository.getAll().first().first().id,
            spatialGridContent = SpatialGridContent.RANDOM,
            initPositionX = 0,
            initPositionY = 0
        )

        val sim2 = simulationFactory.create(
            name = "Simulation №2",
            width = 2048, height = 2048,
            ruleId = ruleRepository.getAll().first().first().id,
            spatialGridContent = SpatialGridContent.RANDOM,
            initPositionX = 0,
            initPositionY = 0
        )

        simulationRepository.put(sim1)
        simulationRepository.put(sim2)
    }
}