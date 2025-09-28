package com.calmperson.cellularengine.domain.simulation

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.domain.engine.grid.GridRuleController
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocketSide
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocket
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer

import kotlinx.coroutines.CoroutineScope
import kotlin.math.atan2
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

public class Simulation {

    public companion object {
        private val TAG = Simulation::class.simpleName
    }

    public val id: Short
    public val spatialGridTripleBuffer: SpatialGridTripleBuffer
    private val ruleController: GridRuleController

    private val leftSocket: SimulationSocket
    private val topSocket: SimulationSocket
    private val rightSocket: SimulationSocket
    private val bottomSocket: SimulationSocket

    public constructor(
        id: Short,
        width: Int, height: Int,
        coroutineScope: CoroutineScope,
    ) {
        this.id = id

        val widthInChunks = ceil(width / CHUNK_SIZE.toDouble()).toInt()
        val heightInChunks = ceil(height / CHUNK_SIZE.toDouble()).toInt()

        this.spatialGridTripleBuffer = SpatialGridTripleBuffer(id, widthInChunks, heightInChunks, CHUNK_SIZE)

        this.leftSocket = SimulationSocket(id, SimulationSocketSide.LEFT, spatialGridTripleBuffer.back.totalHeight)
        this.topSocket = SimulationSocket(id, SimulationSocketSide.TOP,spatialGridTripleBuffer.back.totalWidth)
        this.rightSocket = SimulationSocket(id, SimulationSocketSide.RIGHT,spatialGridTripleBuffer.back.totalHeight)
        this.bottomSocket = SimulationSocket(id, SimulationSocketSide.BOTTOM,spatialGridTripleBuffer.back.totalWidth)

        this.ruleController = GridRuleController(coroutineScope, spatialGridTripleBuffer, CHUNK_SIZE)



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
                    spatialGridTripleBuffer.back.put(x, y, DEFAULT_CELL_STATE)
                }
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
        ruleController.start()
    }

    public fun stop() {
        ruleController.stop()
    }

    public fun scaleUpdateRate(scaleFactor: Int) {
        ruleController.scaleDelay(scaleFactor)
    }

    public fun isRunning(): Boolean {
        return ruleController.isRunning
    }

    /*
    public fun addCells(
        start: Int, top: Int, end: Int, bottom: Int, cellData: Byte = DEFAULT_CELL_STATE
    ) {
        if (ruleController.isRunning) {
            ErrorBroadcast.emit("You cannot add cells while simulation is running.")
            return
        }
        val list = ObjectArrayList<PendingCell>(abs(end - start) * abs(bottom - end))
        for (x in start..end) {
            for (y in top..bottom) {
                list.add(PendingCell(x, y, cellData))
            }
        }
        //updateBufferController.addCells(list)
    }

    public fun removeCells(start: Int, top: Int, end: Int, bottom: Int) {
        if (ruleController.isRunning) {
            ErrorBroadcast.emit("You cannot remove cells while simulation is running.")
            return
        }
        val list = ObjectArrayList<PendingCell>(abs(end - start) * abs(bottom - end))
        for (x in start..end) {
            for (y in top..bottom) {
                list.add(PendingCell(x, y, null))
            }
        }
        //updateBufferController.addCells(list)
    }

     */

    public fun clear() {
        ruleController.clear()
    }

}
