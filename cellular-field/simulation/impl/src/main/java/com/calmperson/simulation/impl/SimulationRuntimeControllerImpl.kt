package com.calmperson.simulation.impl

import android.util.Log
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.data.SimulationRepository
import com.calmperson.simulation.api.SimulationRuntimeController
import com.calmperson.simulation.api.state.SimulationStateStorage
import com.calmperson.simulation.api.statistics.SimulationStatistics
import com.calmperson.simulation.api.statistics.SimulationStatisticsManager
import com.calmperson.simulation.api.statistics.CellStateStats
import com.calmperson.simulation.impl.state.SimulationStatisticsStateImpl
import com.calmperson.simulation.impl.state.SpatialGridBoundsStateImpl
import com.calmperson.simulation.impl.state.SpatialGridStateImpl
import com.calmperson.simulation.impl.statistics.SimulationStatisticsImpl
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.uuid.ExperimentalUuidApi

class SimulationRuntimeControllerImpl(
    private val offRenderProcessor: OffRenderProcessor,
    private val spatialGridManager: SpatialGridManager,
    private val spatialGridBoundsManager: SpatialGridBoundsManager,
    private val simulationStatisticsManager: SimulationStatisticsManager,
    private val simulationRepository: SimulationRepository,
    private val simulationStateStorage: SimulationStateStorage,
    private val ruleManager: RuleRepository,
    private val tileSize: TileSize
) : SimulationRuntimeController {

    companion object {
        private val TAG = SimulationRuntimeController::class.simpleName!!
    }

    private val tasks = ConcurrentHashMap<Long, UUID>()

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun stepForward(id: Long, tileSize: TileSize) {
        val simulation = withContext(Dispatchers.IO) { simulationRepository.get(id) } ?: throw IllegalStateException("stepForward: No Simulation found for id=$id")
        val rule = withContext(Dispatchers.IO) { ruleManager.get(simulation.ruleId) } ?: throw IllegalStateException()
        val statistics = simulationStatisticsManager.get(id) as SimulationStatisticsImpl

        spatialGridManager.setColors(
            id = simulation.id,
            colors = when (rule) {
                is Rule.Commited -> rule.colorScheme.getColors()
                is Rule.Draft -> emptyList()
            }

        )

        val shader = (rule as? Rule.Commited)?.shader ?: return
        spatialGridManager.submitTask(
            id = simulation.id,
            fragmentShader = shader,
            tileSize = tileSize,
            onEnd = statistics::update
        )
    }

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun start(id: Long, tileSize: TileSize) {
        val simulation = withContext(Dispatchers.IO) { simulationRepository.get(id) } ?: throw IllegalStateException("start: No Simulation found for id=$id")
        val rule = withContext(Dispatchers.IO) { ruleManager.get(simulation.ruleId) } ?: throw IllegalStateException("start: No Rule found for id=${simulation.ruleId}")
        val statistics = simulationStatisticsManager.get(id) as SimulationStatisticsImpl

        spatialGridManager.setColors(
            id = simulation.id,
            colors = when (rule) {
                is Rule.Commited -> rule.colorScheme.getColors()
                is Rule.Draft -> emptyList()
            }
        )

        val shader = (rule as? Rule.Commited)?.shader ?: return
        val taskId = spatialGridManager.submitRepeatableTask(
            id = simulation.id,
            fragmentShader = shader,
            tileSize = tileSize,
            onEnd = statistics::update
        )
        tasks[simulation.id] = taskId
    }

    override suspend fun stop(id: Long) {
        tasks[id]?.let { taskId -> offRenderProcessor.cancelTask(taskId) }
        tasks.remove(id)
    }

    override suspend fun isActive(id: Long): Boolean {
        return tasks[id]?.let { id -> offRenderProcessor.isTaskActive(id) } ?: false
    }

    override suspend fun sync(simulations: List<Simulation>) {
        syncGrids(simulations, spatialGridManager.getAll())
        syncBounds(simulations, spatialGridBoundsManager.getAll())
        syncStatistics(simulations, simulationStatisticsManager.getAll())
    }

    @OptIn(ExperimentalUuidApi::class)
    private suspend fun syncGrids(expected: List<Simulation>, actual: List<SpatialGridInstance>) {
        val expectedIds = expected.mapTo(HashSet()) { it.id }
        val actualIds = actual.mapTo(HashSet()) { it.id }

        // Delete
        for (grid in actual) {
            if (grid.id in expectedIds) continue

            spatialGridManager.delete(grid.id)
            withContext(Dispatchers.IO) {
                simulationStateStorage.deleteSpatialGridState(grid.id)
            }
        }

        for (simulation in expected) {

            val rule = withContext(Dispatchers.IO) { ruleManager.get(simulation.ruleId) } ?: throw IllegalStateException()
            val colors = when (rule) {
                is Rule.Commited -> rule.colorScheme.getColors()
                is Rule.Draft -> emptyList()
            }

            if (simulation.id in actualIds) {
                spatialGridManager.setColors(simulation.id, colors)

                // Invalidate the GPU simulation if the source rule changed.
                // The GPU scheduler is isolated from the domain state, so the already
                // compiled shader may continue execution with an obsolete rule snapshot.
                // This is not UB, but the result would no longer correspond to the current model.
                stop(simulation.id)

                continue
            }

            // Create
            val widthInTiles = tileSize.sizeInTiles(simulation.width)
            val heightInTiles = tileSize.sizeInTiles(simulation.height)

            spatialGridManager.create(
                id = simulation.id,
                tileSize = tileSize,
                widthInTiles = widthInTiles,
                heightInTiles = heightInTiles,
                spatialGridInitialContent = simulation.initialFieldContent
            )

            spatialGridManager.setColors(simulation.id, colors)

            val savedState = withContext(Dispatchers.IO) {
                simulationStateStorage.getSpatialGridState(simulation.id)
            } ?: continue
            spatialGridManager.applyByteArray(simulation.id, savedState.field)
        }
    }

    private suspend fun syncBounds(expected: List<Simulation>, actual: List<SpatialGridBounds>) {
        val expectedIds = expected.mapTo(HashSet()) { it.id }
        val actualIds = actual.mapTo(HashSet()) { it.id }

        // Delete
        for (bounds in actual) {
            if (bounds.id in expectedIds) continue

            spatialGridBoundsManager.delete(bounds.id)
            withContext(Dispatchers.IO) {
                simulationStateStorage.deleteSpatialGridBoundsState(bounds.id)
            }
        }

        for (simulation in expected) {
            if (simulation.id in actualIds) continue

            // Create
            val widthInTiles = tileSize.sizeInTiles(simulation.width)
            val heightInTiles = tileSize.sizeInTiles(simulation.height)

            spatialGridBoundsManager.create(
                id = simulation.id,
                x = simulation.initPositionX shr tileSize.log2,
                y = simulation.initPositionY shr tileSize.log2,
                width = widthInTiles,
                height = heightInTiles
            )

            val savedState = withContext(Dispatchers.IO) {
                simulationStateStorage.getSpatialGridBoundsState(simulation.id)
            } ?: continue
            spatialGridBoundsManager.set(
                id = simulation.id,
                minX = savedState.minX,
                minY = savedState.minY,
                maxX = savedState.maxX,
                maxY = savedState.maxY
            )
        }
    }

    private suspend fun syncStatistics(expected: List<Simulation>, actual: List<SimulationStatistics>) {
        val expectedIds = expected.mapTo(HashSet()) { it.id }
        val actualIds = actual.mapTo(HashSet()) { it.id }

        // Delete
        for (statistics in actual) {
            if (statistics.id in expectedIds) continue

            simulationStatisticsManager.remove(statistics.id)
            withContext(Dispatchers.IO) {
                simulationStateStorage.deleteSimulationStatisticsState(statistics.id)
            }
        }

        for (simulation in expected) {
            if (simulation.id in actualIds) continue

            // Create
            simulationStatisticsManager.create(simulation.id)

            val savedState = withContext(Dispatchers.IO) {
                simulationStateStorage.getSimulationStatisticsState(simulation.id)
            } ?: continue
            val statistics = simulationStatisticsManager.get(simulation.id) as SimulationStatisticsImpl
            statistics.set(
                genNumber = savedState.genNumber,
                averageGenDuration = savedState.averageGenDuration,
                lastGenDuration = savedState.lastGenDuration
            )
        }
    }

    override suspend fun move(id: Long, x: Int, y: Int) {
        val tileX: Int = x shr tileSize.log2
        val tileY: Int = y shr tileSize.log2

        spatialGridBoundsManager.move(id, tileX, tileY)
    }

    override suspend fun getAt(x: Int, y: Int): SpatialGridInstance? {
        val tileX: Int = x shr tileSize.log2
        val tileY: Int = y shr tileSize.log2

        return spatialGridBoundsManager.get(tileX, tileY)?.let { bounds ->
            spatialGridManager.get(bounds.id)
        } ?: run {
            Log.w(TAG, "getAt: No SpatialGrid found at (x=$x, y=$y)"); null
        }
    }

    override suspend fun putCells(x: Int, y: Int, cellStateId: UByte, radius: Int) {
        val tileX: Int = x shr tileSize.log2
        val tileY: Int = y shr tileSize.log2
        val bounds = spatialGridBoundsManager.get(tileX, tileY) ?: throw IllegalStateException("putCells: No SpatialGrid found at (x=$x, y=$y)")

        val normX = x - (bounds.minX shl tileSize.log2)
        val normY = y - (bounds.minY shl tileSize.log2)

        spatialGridManager.putCells(
            id = bounds.id,
            centerX = normX,
            centerY = normY,
            cellStateId = cellStateId,
            radius = radius
        )
    }

    override suspend fun applyInputBuffer(id: Long) {
        spatialGridManager.applyInputBuffer(id).await()
    }

    override suspend fun requestSimulationFieldStats(id: Long): List<CellStateStats> {
        val arr = spatialGridManager.toByteArray(id)

        val count = IntArray(256)//IntArray(CellStateColorTable.STATES_NUMBER)
        for (cellStateId in arr) {
            count[cellStateId.toUByte().toInt()]++
        }

        val totalCount = arr.size.toFloat()
        return count.mapIndexed { state, count ->
            CellStateStats(
                state = state.toUByte(),
                count = count,
                percentage = count / totalCount
            )
        }
    }

    override suspend fun getBounds(id: Long): SpatialGridBounds {
        return spatialGridBoundsManager.get(id)
    }

    override suspend fun saveState(id: Long) {
        val bounds = spatialGridBoundsManager.get(id).copy()
        val field = spatialGridManager.toByteArray(id)
        val statistics = simulationStatisticsManager.get(id)

        val spatialGridState = SpatialGridStateImpl(
            id = id,
            field = field
        )
        val spatialGridBoundsState = SpatialGridBoundsStateImpl(
            id = id,
            minX = bounds.minX,
            minY = bounds.minY,
            maxX = bounds.maxX,
            maxY = bounds.maxY
        )
        val simulationStatisticsState = SimulationStatisticsStateImpl(
            id = id,
            genNumber = statistics.genNumber,
            lastGenDuration = statistics.lastGenDuration,
            averageGenDuration = statistics.averageGenDuration
        )

        withContext(Dispatchers.IO) {
            simulationStateStorage.putSpatialGridState(spatialGridState)
            simulationStateStorage.putSpatialGridBoundsState(spatialGridBoundsState)
            simulationStateStorage.putSimulationStatisticsState(simulationStatisticsState)
        }
    }

    override suspend fun reset(id: Long) {
        val simulation = withContext(Dispatchers.IO) {
            simulationRepository.get(id)
        } ?: throw IllegalStateException()

        stop(id)

        spatialGridManager.fillWith(id, simulation.initialFieldContent)

        // Recreate statistics to avoid updating stale instances
        simulationStatisticsManager.create(id)

        withContext(Dispatchers.IO) {
            simulationStateStorage.deleteSpatialGridState(id)
            simulationStateStorage.deleteSpatialGridBoundsState(id)
            simulationStateStorage.deleteSimulationStatisticsState(id)
        }
    }

}