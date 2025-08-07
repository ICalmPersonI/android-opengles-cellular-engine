package com.calmperson.cellularengine.contoller

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE
import com.calmperson.cellularengine.ErrorBroadcast
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.engine.line.LineRuleController
import com.calmperson.cellularengine.engine.line.LineUpdateBuffer
import com.calmperson.cellularengine.engine.line.LineUpdateBufferController
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.CoroutineScope
import kotlin.math.abs

public class CellularEngineController(
    spatialGridDoubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    coroutineScope: CoroutineScope
)  {

    /*
    private val updateBuffer = GridUpdateBuffer(SPATIAL_GRID_SIZE, CHUNK_SIZE)
    private val updateController = GridUpdateBufferController(spatialGridDoubleBuffer, updateBuffer)
    private val ruleController = GridRuleController(coroutineScope, updateController, updateBuffer)

     */

    private val updateBuffer = LineUpdateBuffer(SPATIAL_GRID_SIZE, CHUNK_SIZE)
    private val updateController = LineUpdateBufferController(spatialGridDoubleBuffer, updateBuffer)
    private val ruleController = LineRuleController(coroutineScope, updateController, updateBuffer)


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
        //updateController.addCells(list)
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
        //updateController.addCells(list)
    }

    public fun clear() {
        ruleController.clear()
        ErrorBroadcast.clear()
    }

}