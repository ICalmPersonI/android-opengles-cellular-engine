package com.calmperson.cellularengine.contoller

import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.rule.RuleExecutor
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.CoroutineScope
import kotlin.math.abs

public class CellularEngineController(
    spatialGridDoubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    coroutineScope: CoroutineScope
)  {

    private val updateController = UpdateController(spatialGridDoubleBuffer)
    private var ruleExecutor = RuleExecutor(coroutineScope, updateController)

    public fun start() {
        ruleExecutor.start()
    }

    public fun stop() {
        ruleExecutor.stop()
    }

    public fun scaleUpdateRate(scaleFactor: Int) {
        ruleExecutor.scaleDelay(scaleFactor)
    }

    public fun isRunning(): Boolean {
        return ruleExecutor.isRunning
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
        if (!ruleExecutor.isRunning) {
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
        if (!ruleExecutor.isRunning) {
            updateController.copyFromActiveToPendingBuffer()
            updateController.update()
        }
    }

    public fun clear() {
        ruleExecutor.clear()
    }

}