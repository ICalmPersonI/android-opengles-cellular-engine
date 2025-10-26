package com.calmperson.cellularengine.domain.simulation

import com.calmperson.cellularengine.domain.cellstate.CellStateRegistry
import com.calmperson.cellularengine.domain.cellstate.CellStateRegistry.CELL_STATES_NUMBER
import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocket
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocketSide
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer
import com.calmperson.cellularengine.domain.spatialgrid.processor.SpatialGridCoreProcessor
import com.calmperson.cellularengine.domain.spatialgrid.processor.SpatialGridEdgeProcessor
import kotlinx.coroutines.CoroutineScope
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

public class Simulation {

    public companion object {
        private val TAG = Simulation::class.simpleName
    }

    public val id: Short
    public val spatialGridTripleBuffer: SpatialGridTripleBuffer
    private val simulationController: SimulationController

    private val transitionTable: CellStateTransitionTable

    private val leftSocket: SimulationSocket
    private val topSocket: SimulationSocket
    private val rightSocket: SimulationSocket
    private val bottomSocket: SimulationSocket

    public constructor(
        id: Short,
        width: Int, height: Int,
        transitionTable: CellStateTransitionTable,
        coroutineScope: CoroutineScope,
    ) {
        this.id = id

        val widthInChunks = ceil(width / SpatialGrid.CHUNK_SIZE.toDouble()).toInt()
        val heightInChunks = ceil(height / SpatialGrid.CHUNK_SIZE.toDouble()).toInt()

        this.spatialGridTripleBuffer = SpatialGridTripleBuffer(id, widthInChunks, heightInChunks)

        this.transitionTable = transitionTable;

        this.leftSocket = SimulationSocket(id, SimulationSocketSide.LEFT, spatialGridTripleBuffer.back.height)
        this.topSocket = SimulationSocket(id, SimulationSocketSide.TOP,spatialGridTripleBuffer.back.width)
        this.rightSocket = SimulationSocket(id, SimulationSocketSide.RIGHT,spatialGridTripleBuffer.back.height)
        this.bottomSocket = SimulationSocket(id, SimulationSocketSide.BOTTOM,spatialGridTripleBuffer.back.width)


        val spatialGridCoreProcessor = SpatialGridCoreProcessor(transitionTable)
        val spatialGridEdgeProcessor = SpatialGridEdgeProcessor(transitionTable)
        this.simulationController = SimulationController(
            coroutineScope, spatialGridTripleBuffer,
            spatialGridCoreProcessor, spatialGridEdgeProcessor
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



        for (x in 0..<totalWidth) {
            for (y in 0..<totalHeight) {
                spatialGridTripleBuffer.back.put(x, y, Random.nextInt(0, CELL_STATES_NUMBER).toByte())
            }
        }




        spatialGridTripleBuffer.update()
    }


    public fun getSocket(side: SimulationSocketSide): SimulationSocket {
        return when (side) {
            SimulationSocketSide.LEFT -> leftSocket
            SimulationSocketSide.TOP -> topSocket
            SimulationSocketSide.RIGHT -> rightSocket
            SimulationSocketSide.BOTTOM -> bottomSocket
        }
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

    public fun isRunning(): Boolean {
        return simulationController.isRunning
    }

    public fun clear() {
        simulationController.clear()
    }

    public fun getCellStateRegistry(): CellStateRegistry {
        return transitionTable.cellStateRegistry
    }

}
