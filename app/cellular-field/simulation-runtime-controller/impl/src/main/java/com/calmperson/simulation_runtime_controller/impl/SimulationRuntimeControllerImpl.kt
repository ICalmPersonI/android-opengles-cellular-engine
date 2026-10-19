package com.calmperson.simulation_runtime_controller.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.simulation_runtime_controller.api.SimulationRuntimeController
import com.calmperson.simulation_runtime_controller.api.statistics.SimulationStatisticsData
import com.calmperson.simulation_runtime_controller.impl.statistics.SimulationStatisticsImpl
import com.calmperson.spatial_grid.api.SpatialGridManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlin.concurrent.atomics.AtomicReference
import kotlin.concurrent.atomics.ExperimentalAtomicApi
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalAtomicApi::class, ExperimentalUuidApi::class)
class SimulationRuntimeControllerImpl(
    private val spatialGridManager: SpatialGridManager,
    private val ruleRepository: RuleRepository
) : SimulationRuntimeController {

    private val _statistics = SimulationStatisticsImpl()

    override val statistics: SharedFlow<SimulationStatisticsData>
        get() = _statistics.flow

    private val activeRepeatableTaskId = AtomicReference<Uuid?>(null)

    private val _isSimulationActive = MutableStateFlow(false)
    override val isSimulationActive: StateFlow<Boolean>
        get() = _isSimulationActive.asStateFlow()


    @OptIn(ExperimentalUuidApi::class)
    override suspend fun stepForward(ruleId: Uuid) {
        val rule = withContext(Dispatchers.IO) { ruleRepository.get(ruleId) } ?: throw IllegalStateException()

        spatialGridManager.setColorScheme(
            colors = when (rule) {
                is Rule.Commited -> rule.colorScheme.getColors()
                is Rule.Draft -> emptyList()
            }
        )

        val shader = (rule as? Rule.Commited)?.transitionShader ?: throw IllegalStateException()
        spatialGridManager.submitTransition(
            transitionShader = shader,
            onEnd = _statistics::update
        )
    }

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun start(ruleId: Uuid) {
        if (activeRepeatableTaskId.load() != null) throw IllegalStateException()

        val rule = withContext(Dispatchers.IO) { ruleRepository.get(ruleId) } ?: throw IllegalStateException()

        spatialGridManager.setColorScheme(
            colors = when (rule) {
                is Rule.Commited -> rule.colorScheme.getColors()
                is Rule.Draft -> emptyList()
            }
        )

        val shader = (rule as? Rule.Commited)?.transitionShader ?: throw IllegalStateException()
        println(shader)
        val taskId = spatialGridManager.submitRepeatableTransition(
            transitionShader = shader,
            onEnd = _statistics::update
        )

        activeRepeatableTaskId.store(taskId)
        _isSimulationActive.emit(true)
    }

    override suspend fun stop() {
        val taskId = activeRepeatableTaskId.load() ?: return
        spatialGridManager.cancelRepeatableTransition(taskId)
        activeRepeatableTaskId.store(null)
        _isSimulationActive.emit(false)
    }

    override suspend fun setColorScheme(ruleId: Uuid) {
        val rule = withContext(Dispatchers.IO) { ruleRepository.get(ruleId) } ?: throw IllegalStateException()

        spatialGridManager.setColorScheme(
            colors = when (rule) {
                is Rule.Commited -> rule.colorScheme.getColors()
                is Rule.Draft -> emptyList()
            }
        )
    }

    override fun isGridEmpty(): Boolean = spatialGridManager.isGridEmpty()

    override suspend fun putCells(x: Int, y: Int, cellState: UByte, radius: Int) {
        val context = spatialGridManager.get()

        val bounds = context.bounds

        val log2 = context.size.log2
        val normX = x - (bounds.minTileX shl log2)
        val normY = y - (bounds.minTileY shl log2)

        spatialGridManager.putCells(
            centerX = normX,
            centerY = normY,
            cellState = cellState,
            radius = radius
        )
    }

    override suspend fun reset(ruleId: Uuid) {
        val rule = withContext(Dispatchers.IO) { ruleRepository.get(ruleId) } ?: throw IllegalStateException()

        spatialGridManager.setColorScheme(
            colors = when (rule) {
                is Rule.Commited -> rule.colorScheme.getColors()
                is Rule.Draft -> emptyList()
            }
        )

        val shader = (rule as? Rule.Commited)?.initialStateShader ?: throw IllegalStateException()

        spatialGridManager.fill(fillShader = shader)
        _statistics.reset()
    }


    override suspend fun applyInputBuffer() {
        spatialGridManager.applyInputBuffer().await()
    }

}