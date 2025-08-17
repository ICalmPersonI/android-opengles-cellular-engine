package com.calmperson.cellularengine.domain.simulation

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.ErrorBroadcast
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridDoubleBuffer
import com.calmperson.cellularengine.domain.engine.core.UpdateBuffer
import com.calmperson.cellularengine.domain.engine.core.UpdateBufferController
import com.calmperson.cellularengine.domain.engine.grid.GridRuleController
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.CoroutineScope
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

public class Simulation(
    public val id: Short,
    public var chunkX: Int, public var chunkY: Int,
    width: Int, height: Int,
    coroutineScope: CoroutineScope,
) {

    public val gridWidth: Int = (((width + CHUNK_SIZE - 1) / CHUNK_SIZE) * CHUNK_SIZE) / CHUNK_SIZE
    public val gridHeight: Int = (((height + CHUNK_SIZE - 1) / CHUNK_SIZE) * CHUNK_SIZE) / CHUNK_SIZE

    private val updateBuffer = UpdateBuffer(gridWidth, gridHeight, CHUNK_SIZE)
    private val spatialGridDoubleBuffer = SpatialGridDoubleBuffer(gridWidth, gridHeight, CHUNK_SIZE)
    private val updateBufferController = UpdateBufferController(spatialGridDoubleBuffer, updateBuffer)
    private val ruleController = GridRuleController(coroutineScope, updateBufferController, updateBuffer, gridWidth, gridHeight, CHUNK_SIZE)

    init {
        val w = ((gridWidth * CHUNK_SIZE) / 2) - 1
        val h = ((gridHeight * CHUNK_SIZE) / 2) - 1
        for (x in -w..w) {
            for (y in -h..h) {

                val r = sqrt((x * x + y * y).toDouble())
                val angle = atan2(y.toDouble(), x.toDouble())
                val value = sin(r / 20 + cos(angle * 3))
                if (value > 0.9) {
                    updateBuffer.put(x, y, DEFAULT_CELL_STATE)
                }

            }
        }
        updateBufferController.update()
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
        updateBufferController.addCells(list)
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
        updateBufferController.addCells(list)
    }

    public fun getGrid(): SpatialGrid {
        return spatialGridDoubleBuffer.getActive()
    }

    public fun markAllChunksDirty() {
        if (!ruleController.isRunning) {
            spatialGridDoubleBuffer.getActive().markAllChunksDirty()
            return
        }
        updateBufferController.markAllChunksDirty()
    }

    public fun clear() {
        ruleController.clear()
    }

}
