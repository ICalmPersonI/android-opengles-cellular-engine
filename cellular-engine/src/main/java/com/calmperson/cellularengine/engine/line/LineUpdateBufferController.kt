package com.calmperson.cellularengine.engine.line

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.engine.core.UpdateBufferController
import kotlin.random.Random

public class LineUpdateBufferController(
    private val doubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    private val updateBuffer: LineUpdateBuffer
) : UpdateBufferController {

    private var _worldY: Int = 0
    public val worldY: Int
        get() = _worldY

    init {
        for (x in -1000..1000) {
            if (Random.Default.nextInt() % 2 == 0) {
                updateBuffer.put(x, 0, Constants.DEFAULT_CELL_STATE)
            }
        }
        update()
        _worldY--
    }


    override fun update() {
        doubleBuffer.getPendingBuffer().copy(updateBuffer)
        doubleBuffer.swap()
        updateBuffer.clear()
        _worldY++
    }

    override fun getCurrentGen(): SpatialGrid {
        return doubleBuffer.getActive()
    }


}