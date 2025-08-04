package com.calmperson.cellularengine.contoller

import com.calmperson.cellularengine.Constants.DEAD_CELL
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.system.measureTimeMillis

public class UpdateController(
    private val doubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    private val updateBuffer: UpdateBuffer
) {

    public companion object {
        private val TAG = UpdateController::class.simpleName
    }

    init {
        val duration = measureTimeMillis {
            /*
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
             */

            for (x in -10..10) {
                for (y in -10..10) {
                    updateBuffer.put(x, y, DEFAULT_CELL_STATE)
                }
            }

        }
        System.err.println("Spatial Grid filling took $duration ms.")
        update()

    }

    public fun update() {
        doubleBuffer.getPendingBuffer().replace(updateBuffer)
        doubleBuffer.swap()
        updateBuffer.clear()
    }


    public fun getCurrentGen(): SpatialGrid {
        return doubleBuffer.getActive()
    }

    public fun addCells(cells: List<PendingCell>) {
        updateBuffer.copyFrom(doubleBuffer.getActive())
        for (cell in cells) {
            if (cell.state == null) {
                //Remove cell
                updateBuffer.put(cell.x, cell.y, DEAD_CELL)
                continue
            }
            updateBuffer.put(cell.x, cell.y, cell.state)
        }
        doubleBuffer.getPendingBuffer().replace(updateBuffer)
        doubleBuffer.swap()
    }

}