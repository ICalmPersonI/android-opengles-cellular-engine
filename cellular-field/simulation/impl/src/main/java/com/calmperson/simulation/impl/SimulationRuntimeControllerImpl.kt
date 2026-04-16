package com.calmperson.simulation.impl

import android.util.Log
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.simulation.api.SimulationManager
import com.calmperson.simulation.api.SimulationRuntimeController
import com.calmperson.spatial_grid.api.InitialContent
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
    private val tileSize: TileSize
) : SimulationRuntimeController {

    companion object {
        private val TAG = SimulationRuntimeController::class.simpleName!!
    }

    private val tasks = ConcurrentHashMap<Long, UUID>()

    override suspend fun start(simId: Long, tileSize: TileSize) {
        val simulation = simulationManager.get(simId) ?: return

        spatialGridManager.submitRepeatableTask(
            id = simulation.id,
            fragmentShader = simulation.rule.fragmentShader,
            tileSize = tileSize
        ) { executionDuration ->
            simulationManager.updateStatistic(
                id = simulation.id,
                genDuration = executionDuration.toInt(),
                spatialGridBuffer = null
            )
        }?.let { taskId -> tasks[simulation.id] = taskId }
    }

    override suspend fun stop(simId: Long) {
        tasks[simId]?.let { taskId -> offRenderProcessor.cancelTask(taskId) }
        tasks.remove(simId)
    }

    override suspend fun isActive(simId: Long): Boolean = tasks[simId]?.let { id -> offRenderProcessor.isTaskActive(id) } ?: false

    override suspend fun create(
        id: Long,
        x: Int, y: Int,
        w: Int, h: Int,
        initialContent: InitialContent
    ) {
        val widthInTiles = tileSize.sizeInTiles(w)
        val heightInTiles = tileSize.sizeInTiles(h)

        spatialGridManager.create(
            id = id,
            tileSize = tileSize,
            widthInTiles = widthInTiles,
            heightInTiles = heightInTiles,
            initialContent = initialContent
        )

        spatialGridBoundsManager.create(
            id = id,
            x = x shr tileSize.log2,
            y = y shr tileSize.log2,
            height = widthInTiles,
            width = heightInTiles
        )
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
        val bounds = spatialGridBoundsManager.get(tileX, tileY)
        if (bounds == null) {
            Log.e(TAG, "putCells: No SpatialGrid found at (x=$x, y=$y)")
            return
        }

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

    override suspend fun requestByteBuffer(id: Long): ByteArray? {
        val arr = spatialGridManager.toByteArray(id)
        if (arr == null) {
            Log.e(TAG, "requestByteBuffer: No SpatialGrid found for id=$id")
            return null
        }
        return arr
    }

    override suspend fun getBounds(id: Long): SpatialGridBounds? {
        val bounds = spatialGridBoundsManager.get(id)
        if (bounds == null) {
            Log.e(TAG, "getBounds: No SpatialGrid found for id=$id")
            return null
        }
        return bounds
    }

    override fun getCellStateColorTable(id: Long): CellStateColorTable? {
        val table = spatialGridManager.get(id)?.cellStateColorTable
        if (table == null) {
            Log.e(TAG, "getCellStateColorTable: No SpatialGrid found for id=$id")
            return null
        }
        return table
    }

}