package com.calmperson.cellularengine.domain.simulation

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.ErrorBroadcast
import com.calmperson.cellularengine.domain.doublebuffer.ThreadSafeDoubleBuffer
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.domain.engine.grid.GridRuleController
import com.calmperson.cellularengine.domain.simulation.model.PendingCell
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridDoubleBuffer

import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.CoroutineScope
import kotlin.math.abs

public class Simulation(
    public val id: Short,
    public val width: Int, public val height: Int,
    public val widthInChunks: Int, public val heightInChunks: Int,
    coroutineScope: CoroutineScope,
) {

    public val spatialGridDoubleBuffer: ThreadSafeDoubleBuffer<SpatialGrid, MutableSpatialGrid> = SpatialGridDoubleBuffer(widthInChunks, heightInChunks, CHUNK_SIZE)
    private val ruleController = GridRuleController(coroutineScope, spatialGridDoubleBuffer, widthInChunks, heightInChunks, CHUNK_SIZE)

    init {
        val w = ((widthInChunks * CHUNK_SIZE) / 2) - 1
        val h = ((heightInChunks * CHUNK_SIZE) / 2) - 1
        for (x in -w..w) {
            for (y in -h..h) {

                /*
                val r = sqrt((x * x + y * y).toDouble())
                val angle = atan2(y.toDouble(), x.toDouble())
                val value = sin(r / 20 + cos(angle * 3))
                if (value > 0.9) {
                    spatialGridDoubleBuffer.getPendingBuffer().put(x, y, DEFAULT_CELL_STATE)
                }

                 */
                spatialGridDoubleBuffer.getPendingBuffer().put(x, y, DEFAULT_CELL_STATE)

            }
        }
        spatialGridDoubleBuffer.update()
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
