package com.calmperson.cellularengine.contoller

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE
import com.calmperson.cellularengine.ErrorBroadcast
import com.calmperson.cellularengine.StatsTracker
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.engine.core.UpdateBuffer
import com.calmperson.cellularengine.engine.core.UpdateBufferController
import com.calmperson.cellularengine.engine.grid.GridRuleController
import com.calmperson.cellularengine.engine.line.Direction
import com.calmperson.cellularengine.engine.line.LineRuleController
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.CoroutineScope
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

public class CellularEngineController(
    spatialGridDoubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    coroutineScope: CoroutineScope
)  {

    private val updateBuffer = UpdateBuffer(SPATIAL_GRID_SIZE, CHUNK_SIZE)

    private val updateController = UpdateBufferController(spatialGridDoubleBuffer, updateBuffer)
    private val ruleController = GridRuleController(coroutineScope, updateController, updateBuffer)


    //private val updateController = UpdateBufferController(spatialGridDoubleBuffer, updateBuffer)
    //private val ruleController = LineRuleController(coroutineScope, updateController, updateBuffer)

    init {
        /*
        ruleController.setStartPoint(0, 0, Direction.BOTTOM)
        for (x in -1000..1000) {
            if (Random.nextInt() % 2 == 0) {
                updateBuffer.put(x, 0, DEFAULT_CELL_STATE)
            }
        }
        updateController.update()

         */

        for (x in -3000..3000) {
            for (y in -3000..3000) {

                val r = sqrt((x * x + y * y).toDouble())
                val angle = atan2(y.toDouble(), x.toDouble())
                val value = sin(r / 20 + cos(angle * 3))
                if (value > 0.9) {
                    updateBuffer.put(x, y, DEFAULT_CELL_STATE)
                }

            }
        }
        updateController.update()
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
        updateController.addCells(list)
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
        updateController.addCells(list)
    }

    public fun clear() {
        ruleController.clear()
        StatsTracker.clear()
        ErrorBroadcast.clear()
    }

}