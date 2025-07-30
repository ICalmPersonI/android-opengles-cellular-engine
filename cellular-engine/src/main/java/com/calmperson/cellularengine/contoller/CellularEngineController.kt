package com.calmperson.cellularengine.contoller

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.rule.RuleBuffer
import com.calmperson.cellularengine.rule.RuleController
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.CoroutineScope
import kotlin.math.abs

public class CellularEngineController(
    spatialGridDoubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    coroutineScope: CoroutineScope
)  {

    private val ruleBuffer = RuleBuffer(SPATIAL_GRID_SIZE, CHUNK_SIZE)
    private val updateController = UpdateController(spatialGridDoubleBuffer, ruleBuffer)
    private val ruleController = RuleController(coroutineScope, updateController, ruleBuffer)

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
        start: Int, top: Int, end: Int, bottom: Int, cellData: Short = DEFAULT_CELL_STATE
    ) {
        val list = ObjectArrayList<PendingCell>(abs(end - start) * abs(bottom - end))
        for (x in start..end) {
            for (y in top..bottom) {
                list.add(PendingCell(x, y, cellData))
            }
        }
        updateController.addToQueue(list)
        if (!ruleController.isRunning) {
            updateController.copyFromActiveToPendingBuffer()
            updateController.update()
        }
    }

    public fun removeCells(start: Int, top: Int, end: Int, bottom: Int) {
        val list = ObjectArrayList<PendingCell>(abs(end - start) * abs(bottom - end))
        for (x in start..end) {
            for (y in top..bottom) {
                list.add(PendingCell(x, y, null))
            }
        }
        updateController.addToQueue(list)
        if (!ruleController.isRunning) {
            updateController.copyFromActiveToPendingBuffer()
            updateController.update()
        }
    }

    public fun clear() {
        ruleController.clear()
    }

}