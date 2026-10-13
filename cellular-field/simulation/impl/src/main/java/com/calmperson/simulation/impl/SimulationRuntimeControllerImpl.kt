package com.calmperson.simulation.impl

import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.simulation.api.SimulationRuntimeController
import com.calmperson.simulation.api.statistics.SimulationStatisticsData
import com.calmperson.simulation.impl.statistics.SimulationStatisticsImpl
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

        val shader = (rule as? Rule.Commited)?.transitionShader?.shader ?: throw IllegalStateException()
        spatialGridManager.submitTask(
            fragmentShader = shader,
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

        val shader = (rule as? Rule.Commited)?.transitionShader?.shader ?: throw IllegalStateException()
        val taskId = spatialGridManager.submitRepeatableTask(
            fragmentShader = shader,
            onEnd = _statistics::update
        )

        activeRepeatableTaskId.store(taskId)
        _isSimulationActive.emit(true)
    }

    override suspend fun stop() {
        val taskId = activeRepeatableTaskId.load() ?: return
        spatialGridManager.cancelTask(taskId)
        activeRepeatableTaskId.store(null)
        _isSimulationActive.emit(false)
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

        val shader = (rule as? Rule.Commited)?.initialStateShader?.shader ?: throw IllegalStateException()

        spatialGridManager.submitResetRequest(
            fragmentShader = shader,
            onEnd = { }
        )
        _statistics.reset()
    }


    override suspend fun applyInputBuffer() {
        spatialGridManager.applyInputBuffer().await()
    }

}