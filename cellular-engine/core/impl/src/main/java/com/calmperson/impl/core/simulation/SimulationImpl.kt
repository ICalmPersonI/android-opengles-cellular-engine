package com.calmperson.impl.core.simulation

import com.calmperson.api.core.Constants.CHUNK_SIZE
import com.calmperson.api.core.simulation.Simulation
import com.calmperson.api.core.simulation.SimulationProcessor
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.texture.Texture
import com.calmperson.impl.core.cell_state.CellStateRegistryImpl
import com.calmperson.impl.core.simulation.input_buffer.MutableSimulationInputBuffer
import com.calmperson.impl.core.simulation.input_buffer.SimulationInputTripleBuffer
import com.calmperson.impl.core.simulation.processor.SimulationProcessorImpl
import com.calmperson.impl.core.spatial_grid.MutableSpatialGrid
import com.calmperson.impl.core.spatial_grid.SpatialGridTripleBuffer
import com.calmperson.rule.api.Rule
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

public class SimulationImpl : Simulation {

    public companion object {
        private val TAG = SimulationImpl::class.simpleName
    }

    public override val id: UUID
    public override val spatialGridTripleBuffer: SpatialGridTripleBuffer
    public override val inputBufferTripleBuffer: SimulationInputTripleBuffer
    public override val cellStateRegistry: CellStateRegistryImpl

    private var rule: Rule
    private val isRunning = AtomicBoolean(false)

    private val statisticsBroadcast: SimulationStatisticsBroadcast

    private val simulationProcessor: SimulationProcessor

    @OptIn(DelicateCoroutinesApi::class, ExperimentalCoroutinesApi::class)
    public constructor(
        id: UUID,
        width: Int, height: Int,
        rule: Rule,
        simulationProcessor: SimulationProcessor,
        glContextExecutor: OffRenderGlContextExecutor,
        textureFactory: suspend (Int, Int) -> Texture
    ) {
        this.id = id

        val widthInChunks = ceil(width / CHUNK_SIZE.toDouble()).toInt()
        val heightInChunks = ceil(height / CHUNK_SIZE.toDouble()).toInt()

        this.spatialGridTripleBuffer = SpatialGridTripleBuffer(id) {
            MutableSpatialGrid(
                width = width,
                height = height,
                glContextExecutor = glContextExecutor,
                textureFactory = textureFactory
            )
        }
        this.inputBufferTripleBuffer = SimulationInputTripleBuffer(id) {
            MutableSimulationInputBuffer(widthInChunks, heightInChunks)
        }
        this.cellStateRegistry = CellStateRegistryImpl()

        this.rule = rule
        this.statisticsBroadcast = SimulationStatisticsBroadcast()

        this.simulationProcessor = simulationProcessor

        val totalWidth = widthInChunks * CHUNK_SIZE
        val totalHeight = heightInChunks * CHUNK_SIZE

        val centerX = totalWidth / 2.0
        val centerY = totalHeight / 2.0

        glContextExecutor.runBlocking {
            for (x in 0 until totalWidth) {
                for (y in 0 until totalHeight) {
                    val shiftedX = x - centerX
                    val shiftedY = y - centerY

                    val r = sqrt((shiftedX * shiftedX + shiftedY * shiftedY))
                    val angle = atan2(shiftedY, shiftedX)

                    val value = sin(r / 20 + cos(angle * 3))
                    if (value > 0.9) {
                        spatialGridTripleBuffer.back.put(x, y, 1)
                    }
                }
            }
            spatialGridTripleBuffer.update()
        }

        /*
        for (x in 0 until totalWidth) {
            for (y in 0 until totalHeight) {
                val value: Byte = Random.nextInt(Byte.MIN_VALUE.toInt(), Byte.MAX_VALUE.toInt()).toByte()
                spatialGridTripleBuffer.back.put(x, y, value)
            }
        }
         */
    }

    public override fun start() {
        isRunning.set(true)
        (simulationProcessor as SimulationProcessorImpl).poll(this, rule)
    }

    public override fun stop() {
        isRunning.set(false)
    }

    public override fun scaleUpdateRate(scaleFactor: Int) {

    }

    public override fun collectStatistics(update: (Int, Int, Float, IntArray) -> Unit): UUID {
        return statisticsBroadcast.subscribe(update)
    }

    public override fun isRunning(): Boolean {
        return isRunning.get()
    }

    public override fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean {
        if (isRunning()) return false

        val back = inputBufferTripleBuffer.back

        val startY = centerY - radius
        val startX = centerX - radius
        val endY = centerY + radius
        val endX = centerX + radius

        var y = startY
        while (y <= endY) {
            var x = startX
            while (x <= endX) {
                back.put(x, y,cellState)
                x++
            }
            y++
        }

        inputBufferTripleBuffer.update()
        return true
    }

    public override fun releaseInputBuffer() {
        /*
        if (inputBufferTripleBuffer.back.isEmpty()) return

        spatialGridTripleBuffer.back.replaceWith(spatialGridTripleBuffer.getActiveBuffer())

        inputBufferTripleBuffer.getActiveBuffer().release(spatialGridTripleBuffer.back)
        spatialGridTripleBuffer.update()

        inputBufferTripleBuffer.clear()

         */
    }

    public override fun dispose() {
        inputBufferTripleBuffer.dispose()
        spatialGridTripleBuffer.dispose()
        System.gc()
    }

}
