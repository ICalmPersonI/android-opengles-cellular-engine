package com.calmperson.core.simulation

import com.calmperson.core.cellstate.CellStateRegistry
import com.calmperson.core.cellstate.CellStateTransitionTable
import com.calmperson.core.simulation.inputbuffer.MutableSimulationInputBuffer
import com.calmperson.core.simulation.inputbuffer.SimulationInputTripleBuffer
import com.calmperson.core.spatialgrid.MutableSpatialGrid
import com.calmperson.core.spatialgrid.SpatialGrid
import com.calmperson.core.spatialgrid.SpatialGridTripleBuffer
import com.calmperson.spatial_grid_processor.SpatialGridProcessor
import com.calmperson.spatial_grid_processor.SpatialGridUtils
import kotlinx.coroutines.CoroutineScope
import java.util.UUID
import kotlin.math.ceil
import kotlin.random.Random

public class Simulation {

    public companion object {
        private val TAG = Simulation::class.simpleName
    }

    public val id: Short
    public val spatialGridTripleBuffer: SpatialGridTripleBuffer
    public val inputTripleBuffer: SimulationInputTripleBuffer
    private val simulationController: SimulationController

    private val transitionTable: CellStateTransitionTable
    private val statisticsBroadcast: SimulationStatisticsBroadcast

    public constructor(
        id: Short,
        width: Int, height: Int,
        transitionTable: CellStateTransitionTable,
        spatialGridProcessor: SpatialGridProcessor,
        spatialGridUtils: SpatialGridUtils,
        coroutineScope: CoroutineScope,
    ) {
        this.id = id

        val widthInChunks = ceil(width / SpatialGrid.CHUNK_SIZE.toDouble()).toInt()
        val heightInChunks = ceil(height / SpatialGrid.CHUNK_SIZE.toDouble()).toInt()

        this.spatialGridTripleBuffer = SpatialGridTripleBuffer(id) {
            MutableSpatialGrid(widthInChunks, heightInChunks, spatialGridUtils)
        }
        this.inputTripleBuffer = SimulationInputTripleBuffer(id) {
            MutableSimulationInputBuffer(widthInChunks, heightInChunks)
        }

        this.transitionTable = transitionTable
        this.statisticsBroadcast = SimulationStatisticsBroadcast()

        this.simulationController = SimulationController(
            coroutineScope, spatialGridTripleBuffer,
            spatialGridProcessor, transitionTable, statisticsBroadcast
        )


        val totalWidth = widthInChunks * SpatialGrid.CHUNK_SIZE
        val totalHeight = heightInChunks * SpatialGrid.CHUNK_SIZE

        val centerX = totalWidth / 2.0
        val centerY = totalHeight / 2.0

        /*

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

         */


        for (x in 0 until totalWidth) {
            for (y in 0 until totalHeight) {
                val value: Byte = Random.nextInt(Byte.MIN_VALUE.toInt(), Byte.MAX_VALUE.toInt()).toByte()
                spatialGridTripleBuffer.back.put(x, y, value)
            }
        }

        spatialGridTripleBuffer.update()
    }

    public fun start() {
        simulationController.start()
    }

    public fun stop() {
        simulationController.stop()
    }

    public fun scaleUpdateRate(scaleFactor: Int) {
        simulationController.scaleDelay(scaleFactor)
    }

    public fun collectStatistics(update: (Int, Int, Float, IntArray) -> Unit): UUID {
        return statisticsBroadcast.subscribe(update)
    }

    public fun isRunning(): Boolean {
        return simulationController.isRunning
    }

    public fun dispose() {
        simulationController.dispose()
    }

    public fun getCellStateRegistry(): CellStateRegistry {
        return transitionTable.cellStateRegistry
    }

    public fun putCells(centerX: Int, centerY: Int, cellState: Byte, radius: Int): Boolean {
        if (isRunning()) return false

        val back = inputTripleBuffer.back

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

        inputTripleBuffer.update()
        return true
    }

    public fun releaseInputBuffer() {
        if (inputTripleBuffer.back.isEmpty) return

        spatialGridTripleBuffer.back.replaceWith(spatialGridTripleBuffer.getActiveBuffer())

        inputTripleBuffer.getActiveBuffer().release(spatialGridTripleBuffer.back)
        spatialGridTripleBuffer.update()

        inputTripleBuffer.clear()
    }

}
