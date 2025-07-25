package com.calmperson.cellularengine.data.spatialgrid

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.contoller.PendingCell
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

public class SpatialGridDoubleBuffer : DoubleBuffer<MutableSpatialGrid>() {

    override val current: AtomicReference<MutableSpatialGrid> = AtomicReference(MutableSpatialGrid(CHUNK_SIZE))
    override var next: MutableSpatialGrid = MutableSpatialGrid(CHUNK_SIZE)

    init {
        val curr = current.get()
        for (x in -5000..5000) {
            for (y in -5000..5000) {
                val r = sqrt((x * x + y * y).toDouble())
                val angle = atan2(y.toDouble(), x.toDouble())
                val value = sin(r / 20 + cos(angle * 3))

                if (value > 0.9) {
                    curr.put(x, y, DEFAULT_CELL_STATE)
                }
            }
        }

    }

    override fun update(grid: MutableSpatialGrid) {
        next.clear()
        grid.copyTo(next)
        swap()
    }

    override fun update(grid: MutableSpatialGrid, additional: ObjectArrayList<PendingCell>) {
        next.clear()
        grid.copyTo(next)

        for (cell in additional) {
            if (cell.state == null) {
                next.remove(cell.x, cell.y)
                continue
            }
            next.put(cell.x, cell.y, cell.state)
        }
        swap()
    }

    override fun get(): MutableSpatialGrid {
        return current.get()
    }

}