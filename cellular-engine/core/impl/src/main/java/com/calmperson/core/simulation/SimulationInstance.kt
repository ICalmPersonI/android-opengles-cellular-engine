package com.calmperson.core.simulation

import com.calmperson.api.Constants.CHUNK_SIZE
import com.calmperson.api.simulation.Simulation
import com.calmperson.core.cellstate.CellStateRegistryImpl
import com.calmperson.core.simulation.inputbuffer.MutableSimulationInputBuffer
import com.calmperson.core.simulation.inputbuffer.SimulationInputTripleBuffer
import com.calmperson.core.spatialgrid.MutableSpatialGrid
import com.calmperson.core.spatialgrid.SpatialGridTripleBuffer
import com.calmperson.rule.api.Rule
import com.calmperson.spatial_grid_processor.SpatialGridProcessorFactory
import com.calmperson.spatial_grid_processor.SpatialGridUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.newSingleThreadContext
import java.util.UUID
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

public class SimulationInstance : Simulation {

    public companion object {
        private val TAG = SimulationInstance::class.simpleName
    }

    public override val id: UUID
    public override val spatialGridTripleBuffer: SpatialGridTripleBuffer
    public override val inputBufferTripleBuffer: SimulationInputTripleBuffer
    public override val cellStateRegistry: CellStateRegistryImpl

    private var rule: Rule
    private val simulationController: SimulationController

    private val statisticsBroadcast: SimulationStatisticsBroadcast

    @OptIn(DelicateCoroutinesApi::class, ExperimentalCoroutinesApi::class)
    public constructor(
        id: UUID,
        width: Int, height: Int,
        spatialGridProcessorFactory: SpatialGridProcessorFactory,
        spatialGridUtils: SpatialGridUtils,
        rule: Rule,
        coroutineScope: CoroutineScope
    ) {
        this.id = id

        val widthInChunks = ceil(width / CHUNK_SIZE.toDouble()).toInt()
        val heightInChunks = ceil(height / CHUNK_SIZE.toDouble()).toInt()

        this.spatialGridTripleBuffer = SpatialGridTripleBuffer(id) {
            MutableSpatialGrid(widthInChunks, heightInChunks, spatialGridUtils)
        }
        this.inputBufferTripleBuffer = SimulationInputTripleBuffer(id) {
            MutableSimulationInputBuffer(widthInChunks, heightInChunks)
        }
        this.cellStateRegistry = CellStateRegistryImpl()

        this.rule = rule
        this.statisticsBroadcast = SimulationStatisticsBroadcast()

        this.simulationController = SimulationController(
            newSingleThreadContext("Simulation №$id Thread."),
            coroutineScope, spatialGridTripleBuffer,
            spatialGridProcessorFactory, statisticsBroadcast,
            rule
        )


        val totalWidth = widthInChunks * CHUNK_SIZE
        val totalHeight = heightInChunks * CHUNK_SIZE

        val centerX = totalWidth / 2.0
        val centerY = totalHeight / 2.0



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



        /*
        for (x in 0 until totalWidth) {
            for (y in 0 until totalHeight) {
                val value: Byte = Random.nextInt(Byte.MIN_VALUE.toInt(), Byte.MAX_VALUE.toInt()).toByte()
                spatialGridTripleBuffer.back.put(x, y, value)
            }
        }

         */


        spatialGridTripleBuffer.update()
    }

    public override fun start() {
        simulationController.start()
    }

    public override fun stop() {
        simulationController.stop()
    }

    public override fun scaleUpdateRate(scaleFactor: Int) {
        simulationController.scaleDelay(scaleFactor)
    }

    public override fun collectStatistics(update: (Int, Int, Float, IntArray) -> Unit): UUID {
        return statisticsBroadcast.subscribe(update)
    }

    public override fun isRunning(): Boolean {
        return simulationController.isRunning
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
        if (inputBufferTripleBuffer.back.isEmpty()) return

        spatialGridTripleBuffer.back.replaceWith(spatialGridTripleBuffer.getActiveBuffer())

        inputBufferTripleBuffer.getActiveBuffer().release(spatialGridTripleBuffer.back)
        spatialGridTripleBuffer.update()

        inputBufferTripleBuffer.clear()
    }

    public override fun dispose() {
        simulationController.dispose()
        inputBufferTripleBuffer.dispose()
        spatialGridTripleBuffer.dispose()
        rule.destroy()
        System.gc()
    }

}
