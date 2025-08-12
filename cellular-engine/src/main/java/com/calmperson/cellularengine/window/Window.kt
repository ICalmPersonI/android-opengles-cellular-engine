package com.calmperson.cellularengine.window

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.ErrorBroadcast
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.data.spatialgrid.SpatialGridDoubleBuffer
import com.calmperson.cellularengine.engine.core.UpdateBuffer
import com.calmperson.cellularengine.engine.core.UpdateBufferController
import com.calmperson.cellularengine.engine.grid.GridRuleController
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.CoroutineScope
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

public class Window(
    private val x: Int, private val y: Int,
    public val width: Int, public val height: Int,
    coroutineScope: CoroutineScope,
) {

    public val gridWidth: Int = roundUpToChunkSize(width) / CHUNK_SIZE
    public val gridHeight: Int = roundUpToChunkSize(height) / CHUNK_SIZE

    private val updateBuffer = UpdateBuffer(gridWidth, gridHeight, CHUNK_SIZE)
    private val spatialGridDoubleBuffer = SpatialGridDoubleBuffer(gridWidth, gridHeight, CHUNK_SIZE)
    private val updateBufferController = UpdateBufferController(spatialGridDoubleBuffer, updateBuffer)
    private val ruleController = GridRuleController(coroutineScope, updateBufferController, updateBuffer, gridWidth, gridHeight, CHUNK_SIZE)

    init {
        val w = width / 2
        val h = height / 2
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

    public fun getY(): Int {
        return y
    }

    public fun getX(): Int {
        return x
    }

    public fun getGrid(): SpatialGrid {
        return spatialGridDoubleBuffer.getActive()
    }

    public fun clear() {
        ruleController.clear()
    }

    private fun roundUpToChunkSize(value: Int): Int {
        return ((value + CHUNK_SIZE - 1) / CHUNK_SIZE) * CHUNK_SIZE
    }

}
