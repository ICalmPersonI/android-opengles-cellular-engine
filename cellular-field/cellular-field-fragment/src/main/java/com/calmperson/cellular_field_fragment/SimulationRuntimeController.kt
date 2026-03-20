package com.calmperson.cellular_field_fragment

import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.simulation.api.SimulationManager
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileSize
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class SimulationRuntimeController(
    private val offRenderProcessor: OffRenderProcessor,
    private val spatialGridManager: SpatialGridManager,
    private val simulationManager: SimulationManager
) {

    private val tasks = ConcurrentHashMap<Long, UUID>()
    suspend fun start(id: Long, tileSize: TileSize) {
        val simulation = simulationManager.get(id) ?: return

        spatialGridManager.submitRepeatableTask(
            id = id,
            fragmentShader = simulation.rule.fragmentShader,
            tileSize = tileSize
        ) { executionDuration ->
            simulationManager.updateStatistic(
                id = id,
                genDuration = executionDuration.toInt(),
                spatialGridBuffer = null
            )
        }?.let { taskId -> tasks[id] = taskId }
    }

    suspend fun stop(id: Long) {
        tasks[id]?.let { taskId -> offRenderProcessor.cancelTask(taskId) }
        tasks.remove(id)
    }

    suspend fun isActive(id: Long): Boolean? = tasks[id]?.let { id -> offRenderProcessor.isTaskActive(id) } ?: false
}