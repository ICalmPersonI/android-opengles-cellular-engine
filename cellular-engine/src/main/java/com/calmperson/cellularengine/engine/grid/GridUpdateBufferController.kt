package com.calmperson.cellularengine.engine.grid

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.engine.core.UpdateBuffer
import com.calmperson.cellularengine.engine.core.UpdateBufferController
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.system.measureTimeMillis

public class GridUpdateBufferController(
    private val doubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    private val updateBuffer: UpdateBuffer
) : UpdateBufferController(doubleBuffer, updateBuffer) {

    public companion object {
        private val TAG = GridUpdateBufferController::class.simpleName
    }

    init {
        val duration = measureTimeMillis {

            for (x in -3000..3000) {
                for (y in -3000..3000) {

                    val r = sqrt((x * x + y * y).toDouble())
                    val angle = atan2(y.toDouble(), x.toDouble())
                    val value = sin(r / 20 + cos(angle * 3))
                    if (value > 0.9) {
                        updateBuffer.put(x, y, Constants.DEFAULT_CELL_STATE)
                    }

                }
            }

        }
        System.err.println("Spatial Grid filling took $duration ms.")
        update()

    }

    public override fun update() {
        doubleBuffer.getPendingBuffer().replace(updateBuffer)
        doubleBuffer.swap()
        updateBuffer.clear(true)
    }

}