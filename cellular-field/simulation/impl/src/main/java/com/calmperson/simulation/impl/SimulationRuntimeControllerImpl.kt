package com.calmperson.simulation.impl

import android.util.Log
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.rule_registry.rule_manager.api.RuleManager
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.SimulationManager
import com.calmperson.simulation.api.SimulationRuntimeController
import com.calmperson.simulation.api.statistics.StateStats
import com.calmperson.spatial_grid.api.SpatialGridContent
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.tile.TileSize
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class SimulationRuntimeControllerImpl(
    private val offRenderProcessor: OffRenderProcessor,
    private val spatialGridManager: SpatialGridManager,
    private val spatialGridBoundsManager: SpatialGridBoundsManager,
    private val simulationManager: SimulationManager,
    private val ruleManager: RuleManager,
    private val tileSize: TileSize
) : SimulationRuntimeController {

    companion object {
        private val TAG = SimulationRuntimeController::class.simpleName!!
    }

    private val tasks = ConcurrentHashMap<Long, UUID>()

    override suspend fun stepForward(id: Long, tileSize: TileSize) {
        val simulation = simulationManager.get(id) ?: return
        val rule = ruleManager.get(simulation.ruleId) ?: return
        spatialGridManager.submitTask(
            id = simulation.id,
            fragmentShader = rule.fragmentShader,
            tileSize = tileSize
        ) { executionDuration ->
            simulationManager.updateStatistic(
                id = simulation.id,
                genDuration = executionDuration.toInt(),
                spatialGridBuffer = null
            )
        }
    }

    override suspend fun start(id: Long, tileSize: TileSize) {
        val simulation = simulationManager.get(id) ?: return
        val rule = ruleManager.get(simulation.ruleId) ?: return

        spatialGridManager.submitRepeatableTask(
            id = simulation.id,
            fragmentShader = rule.fragmentShader,
            tileSize = tileSize
        ) { executionDuration ->
            simulationManager.updateStatistic(
                id = simulation.id,
                genDuration = executionDuration.toInt(),
                spatialGridBuffer = null
            )
        }?.let { taskId -> tasks[simulation.id] = taskId }
    }

    override suspend fun stop(id: Long) {
        tasks[id]?.let { taskId -> offRenderProcessor.cancelTask(taskId) }
        tasks.remove(id)
    }

    override suspend fun isActive(id: Long): Boolean =
        tasks[id]?.let { id -> offRenderProcessor.isTaskActive(id) } ?: false

    override suspend fun sync(simulations: List<Simulation>) {
        syncGrids(simulations, spatialGridManager.getAll())
        syncBounds(simulations, spatialGridBoundsManager.getAll())
    }

    private suspend fun syncGrids(expected: List<Simulation>, actual: List<SpatialGridInstance>) {
        val expectedIds = expected.mapTo(HashSet()) { it.id }
        val actualIds = actual.mapTo(HashSet()) { it.id }

        for (grid in actual) {
            if (grid.id in expectedIds) continue

            spatialGridManager.delete(grid.id)
        }

        for (simulation in expected) {
            if (simulation.id in actualIds) continue

            val widthInTiles = tileSize.sizeInTiles(simulation.width)
            val heightInTiles = tileSize.sizeInTiles(simulation.height)

            val instance = spatialGridManager.create(
                id = simulation.id,
                tileSize = tileSize,
                widthInTiles = widthInTiles,
                heightInTiles = heightInTiles,
                spatialGridContent = simulation.initFieldContent
            )

            instance.cellStateColorTable.fillWith(
                start = Color.rgba8888ToColor(0x00afb9ff),
                end = Color.rgba8888ToColor(0x03045eff)
            )
            instance.cellStateColorTable.edit(1u, Color.WHITE)
        }
    }

    private suspend fun syncBounds(expected: List<Simulation>, actual: List<SpatialGridBounds>) {
        val expectedIds = expected.mapTo(HashSet()) { it.id }
        val actualIds = actual.mapTo(HashSet()) { it.id }

        for (bounds in actual) {
            if (bounds.id in expectedIds) continue

            spatialGridBoundsManager.delete(bounds.id)
        }

        for (simulation in expected) {
            if (simulation.id in actualIds) continue

            val (x, y) = simulation.initPositions

            val widthInTiles = tileSize.sizeInTiles(simulation.width)
            val heightInTiles = tileSize.sizeInTiles(simulation.height)

            spatialGridBoundsManager.create(
                id = simulation.id,
                x = x shr tileSize.log2,
                y = y shr tileSize.log2,
                width = widthInTiles,
                height = heightInTiles
            )
        }
    }

    override suspend fun move(id: Long, x: Int, y: Int) {
        val tileX: Int = x shr tileSize.log2
        val tileY: Int = y shr tileSize.log2

        spatialGridBoundsManager.move(id, tileX, tileY)
    }

    override suspend fun isExist(id: Long): Boolean {
        return spatialGridManager.get(id) != null && spatialGridBoundsManager.get(id) != null
    }

    override suspend fun getAt(x: Int, y: Int): SpatialGridInstance? {
        val tileX: Int = x shr tileSize.log2
        val tileY: Int = y shr tileSize.log2

        return spatialGridBoundsManager.get(tileX, tileY)?.let { bounds ->
            spatialGridManager.get(bounds.id)
        } ?: run {
            Log.e(TAG, "getAt: No SpatialGrid found at (x=$x, y=$y)"); null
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
        spatialGridManager.applyInputBuffer(id)
    }

    override suspend fun requestSimulationFieldStats(id: Long): List<StateStats> {
        val arr = spatialGridManager.toByteArray(id) ?: throw IllegalStateException("requestByteBuffer: No SpatialGrid found for id=$id")
        val bounds = spatialGridBoundsManager.get(id) ?: throw IllegalStateException("requestByteBuffer: No SpatialGrid found for id=$id")

        val count = IntArray(CellStateColorTable.STATES_NUMBER)
        for (cellStateId in arr) {
            count[cellStateId.toUByte().toInt()]++
        }

        val totalCount = arr.size.toFloat()
        return count.mapIndexed { state, count ->
            StateStats(
                state = state.toUByte(),
                count = count,
                percentage = count / totalCount
            )
        }
    }

    override suspend fun getBounds(id: Long): SpatialGridBounds {
        return spatialGridBoundsManager.get(id) ?: throw IllegalStateException("getBounds: No SpatialGrid found for id=$id")
    }

    override suspend fun fillWith(id: Long, spatialGridContent: SpatialGridContent) {
        spatialGridManager.fillWith(id, spatialGridContent)
    }

    override fun getCellStateColorTable(id: Long): CellStateColorTable {
        return spatialGridManager.get(id)?.cellStateColorTable ?: throw IllegalStateException("getCellStateColorTable: No SpatialGrid found for id=$id")
    }

}