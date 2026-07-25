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
    private val ruleBuilder: RuleBuilderFactory,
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

        val gameOfLife = ruleBuilder.withSelf().and(1u).equals(
            arg = 1u,
            thenBranch = ruleBuilder.countNeighbors().isIn(
                args = listOf(2u, 3u),
                thenBranch = ruleBuilder.returns(1u),
                elseBranch = ruleBuilder.returns(0u)
            ),
            elseBranch = ruleBuilder.withSelf().and(1u).equals(
                arg = 0u,
                thenBranch = ruleBuilder.countNeighbors().equals(
                    arg = 3u,
                    thenBranch = ruleBuilder.returns(1u),
                    elseBranch = ruleBuilder.returns(0u)
                ),
                elseBranch = ruleBuilder.returns(0u)
            )
        ).build(name = "GameOfLife")

        val vote = ruleBuilder.countNeighbors().plusSelf().isIn(
            args = listOf(0u, 1u, 2u, 3u, 5u),
            thenBranch = ruleBuilder.withSelf().shl(1u).or(0u),
            elseBranch = ruleBuilder.countNeighbors().plusSelf().isIn(
                args = listOf(4u, 6u, 7u, 8u, 9u),
                thenBranch = ruleBuilder.withSelf().shl(1u).or(1u),
                elseBranch = ruleBuilder.returns(1u)
            )
        ).build(name = "Vote")

        ruleRepository.put(gameOfLife)
        ruleRepository.put(vote)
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
            width = 4096, height = 4096,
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