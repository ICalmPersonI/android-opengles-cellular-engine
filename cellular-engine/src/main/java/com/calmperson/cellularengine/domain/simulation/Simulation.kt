package com.calmperson.cellularengine.domain.simulation

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.ErrorBroadcast
import com.calmperson.cellularengine.domain.engine.grid.GridRuleController
import com.calmperson.cellularengine.domain.simulation.model.PendingCell
import com.calmperson.cellularengine.domain.simulation.socket.SimulationInSocket
import com.calmperson.cellularengine.domain.simulation.socket.SimulationOutSocket
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocketSide
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer

import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.CoroutineScope
import kotlin.math.abs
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

    public val leftOutSocket: SimulationOutSocket
    public val topOutSocket: SimulationOutSocket
    public val rightOutSocket: SimulationOutSocket
    public val bottomOutSocket: SimulationOutSocket

    private val leftInSocket: SimulationInSocket
    private val topInSocket: SimulationInSocket
    private val rightInSocket: SimulationInSocket
    private val bottomInSocket: SimulationInSocket

    public constructor(
        id: Short,
        width: Int, height: Int,
        coroutineScope: CoroutineScope,
    ) {
        this.id = id

        val widthInChunks = ceil(width / CHUNK_SIZE.toDouble()).toInt()
        val heightInChunks = ceil(height / CHUNK_SIZE.toDouble()).toInt()

        this.spatialGridTripleBuffer = SpatialGridTripleBuffer(id, widthInChunks, heightInChunks, CHUNK_SIZE)

        this.leftOutSocket = SimulationOutSocket(id, SimulationSocketSide.LEFT, spatialGridTripleBuffer.back.totalHeight)
        this.topOutSocket = SimulationOutSocket(id, SimulationSocketSide.TOP,spatialGridTripleBuffer.back.totalWidth)
        this.rightOutSocket = SimulationOutSocket(id, SimulationSocketSide.RIGHT,spatialGridTripleBuffer.back.totalHeight)
        this.bottomOutSocket = SimulationOutSocket(id, SimulationSocketSide.BOTTOM,spatialGridTripleBuffer.back.totalWidth)

        this.leftInSocket = SimulationInSocket()
        this.topInSocket = SimulationInSocket()
        this.rightInSocket = SimulationInSocket()
        this.bottomInSocket = SimulationInSocket()

        this.ruleController = GridRuleController(
            coroutineScope, spatialGridTripleBuffer,
            leftOutSocket, topOutSocket,
            rightOutSocket, bottomOutSocket,
            leftInSocket, topInSocket,
            rightInSocket, bottomInSocket,
            CHUNK_SIZE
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
                    spatialGridTripleBuffer.back.put(x, y, DEFAULT_CELL_STATE)
                }
            }
        }
        spatialGridTripleBuffer.update()
    }

    public fun connect(simulation: Simulation, inSocket: SimulationSocketSide, outSocket: SimulationSocketSide): Boolean {
        val `in` = when (inSocket) {
            SimulationSocketSide.LEFT -> leftInSocket
            SimulationSocketSide.TOP -> topInSocket
            SimulationSocketSide.RIGHT -> rightInSocket
            SimulationSocketSide.BOTTOM -> bottomInSocket
        }

        val out = when (outSocket) {
            SimulationSocketSide.LEFT -> simulation.leftOutSocket
            SimulationSocketSide.TOP -> simulation.topOutSocket
            SimulationSocketSide.RIGHT -> simulation.rightOutSocket
            SimulationSocketSide.BOTTOM -> simulation.bottomOutSocket
        }

        return `in`.connect(out)
    }

    public fun getLeftSocketConnectedSimulationId(): Short {
        return leftInSocket.getConnectedSimulationId()
    }

    public fun getTopSocketConnectedSimulationId(): Short {
        return topInSocket.getConnectedSimulationId()
    }

    public fun getRightSocketConnectedSimulationId(): Short {
        return rightInSocket.getConnectedSimulationId()
    }

    public fun getBottomSocketConnectedSimulationId(): Short {
        return bottomInSocket.getConnectedSimulationId()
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

    public fun clear() {
        ruleController.clear()
    }

}
