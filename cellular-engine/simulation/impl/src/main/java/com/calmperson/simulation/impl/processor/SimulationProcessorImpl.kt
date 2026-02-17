package com.calmperson.simulation.impl.processor

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.texture.TextureReadBuffer
import com.calmperson.simulation.api.rule.Rule
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.api.statistic_broadcast.SimulationStatisticBroadcast
import com.calmperson.simulation.api.tile.TileSize
import com.calmperson.simulation.impl.processor.task.ApplyInputBufferTask
import com.calmperson.simulation.impl.processor.task.ComputeRule
import com.calmperson.simulation.impl.processor.task.CountCellStateTask
import com.calmperson.simulation.impl.spatial_grid.MutableSpatialGrid
import com.calmperson.simulation.impl.utils.Utils.readResourceFile
import com.calmperson.simulation.native_ops.api.CellStateCounter
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer
import java.util.UUID

internal class SimulationProcessorImpl(
    offRenderGlContextExecutor: OffRenderGlContextExecutor,
    private val glObjectAllocator: GlObjectAllocator,
    private val cellStateCounter: CellStateCounter,
) : OffRenderProcessor(offRenderGlContextExecutor, glObjectAllocator), SimulationProcessor {

    private val computeRuleTasks = HashMap<Long, UUID>()

    override suspend fun <T : MutableSpatialGrid> computeRule(
        simulationId: Long,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        statisticBroadcast: SimulationStatisticBroadcast,
        rule: Rule,
        tileSize: TileSize
    ) {
        createQueue(simulationId)

        computeRuleTasks[simulationId]?.let { taskId -> cancelTask(taskId) }

        val taskId = UUID.randomUUID()
        val task = ComputeRule(
            id = taskId,
            shaderProgram = glObjectAllocator.createShaderProgram(
                vertexShader = readResourceFile("/shaders/base_vertex.glsl"),
                fragmentShader = rule.fragmentShader
            ),
            tileSize = tileSize.size,
            spatialGridTripleBuffer = spatialGridTripleBuffer,
            statisticBroadcast = statisticBroadcast
        )

        computeRuleTasks[simulationId] = taskId
        pushTask(simulationId, task)
    }

    override suspend fun stopComputingRule(simulationId: Long) {
        computeRuleTasks.remove(simulationId)?.let { taskId -> cancelTask(taskId) }
    }

    override suspend fun isRuleComputing(simulationId: Long): Boolean {
        return computeRuleTasks.get(simulationId)?.let { taskId -> isTaskActive(taskId) } ?: false
    }

    override suspend fun <T : MutableSpatialGrid> applyInputBuffer(
        simulationId: Long,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        inputBuffer: SpatialGridInputBuffer,
        tileSize: TileSize
    ) {
        createQueue(simulationId)

        val task = ApplyInputBufferTask(
            id = UUID.randomUUID(),
            shaderProgram = glObjectAllocator.createShaderProgram(
                vertexShader = readResourceFile("/shaders/base_vertex.glsl"),
                fragmentShader = readResourceFile("/shaders/simulation_processor/copy_fragment.glsl")
            ),
            tileSize = tileSize.size,
            spatialGridTripleBuffer = spatialGridTripleBuffer,
            inputBuffer = inputBuffer
        )

        pushTask(simulationId, task)
    }

    override suspend fun <T : MutableSpatialGrid> updateCellStateCount(
        simulationId: Long,
        spatialGridTripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, T>,
        spatialGridReadBuffer: TextureReadBuffer,
        statisticBroadcast: SimulationStatisticBroadcast
    ) {
        createQueue(simulationId)

        val task = CountCellStateTask(
            id = UUID.randomUUID(),
            spatialGridTripleBuffer = spatialGridTripleBuffer,
            statisticBroadcast = statisticBroadcast,
            cellStateCounter = cellStateCounter,
            textureReadBuffer = spatialGridReadBuffer
        )

        pushTask(simulationId, task)
    }


}