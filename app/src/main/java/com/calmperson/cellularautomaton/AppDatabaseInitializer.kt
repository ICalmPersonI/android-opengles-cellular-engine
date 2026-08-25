package com.calmperson.cellularautomaton

import com.calmperson.cellular_engine.rule.api.RuleBuilderFactory
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.simulation.api.SimulationFactory
import com.calmperson.simulation.api.data.SimulationRepository
import com.calmperson.spatial_grid.api.SpatialGridContent
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTableFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi

class AppDatabaseInitializer(
    private val ruleBuilderFactory: RuleBuilderFactory,
    private val simulationFactory: SimulationFactory,
    private val ruleRepository: RuleRepository,
    private val simulationRepository: SimulationRepository,
    private val cellStateColorTableFactory: CellStateColorTableFactory
) {

    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    fun init() = coroutineScope.launch {
        initRuleTable()
        initSimulationTable()
    }

    fun cancel() {
        coroutineScope.cancel()
    }

    private suspend fun initRuleTable() {
        if (!ruleRepository.isEmpty()) return

        BuiltinCellularAutomatonRules.entries.forEach { rule ->
            val builtRule = with(ruleBuilderFactory) {
                with(rule) { build() }
            }
            ruleRepository.put(builtRule)
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    private suspend fun initSimulationTable() {
        if (!simulationRepository.isEmpty()) return

        val sim1 = simulationFactory.create(
            name = "Simulation №1",
            width = 4096, height = 4096,
            ruleId = ruleRepository.findByName("Vote")!!.id,
            spatialGridContent = SpatialGridContent.RANDOM,
            initPositionX = 0,
            initPositionY = 0,
            cellStateColorTable = cellStateColorTableFactory.create()
        )

        val sim2 = simulationFactory.create(
            name = "Simulation №2",
            width = 2048, height = 2048,
            ruleId = ruleRepository.findByName("Vote")!!.id,
            spatialGridContent = SpatialGridContent.RANDOM,
            initPositionX = 0,
            initPositionY = 0,
            cellStateColorTable = cellStateColorTableFactory.create()
        )

        simulationRepository.put(sim1)
        simulationRepository.put(sim2)
    }
}