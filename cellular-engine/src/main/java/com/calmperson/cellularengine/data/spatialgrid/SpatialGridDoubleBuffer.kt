package com.calmperson.cellularengine.data.spatialgrid

import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_DATA
import com.calmperson.cellularengine.contoller.PendingCell
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import java.util.concurrent.atomic.AtomicReference

public class SpatialGridDoubleBuffer : DoubleBuffer<MutableSpatialGrid>() {

    override val current: AtomicReference<MutableSpatialGrid> = AtomicReference(MutableSpatialGrid(CHUNK_SIZE))
    override var next: MutableSpatialGrid = MutableSpatialGrid(CHUNK_SIZE)

    init {
        /*
        val curr = current.get()
        for (x in -300..300) {
            for (y in -300..300) {
                curr.put(x, y, DEFAULT_CELL_DATA)
            }
        }

         */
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
            if (cell.data == null) {
                next.remove(cell.x, cell.y)
                continue
            }
            next.put(cell.x, cell.y, cell.data)
        }
        swap()
    }

    override fun get(): MutableSpatialGrid {
        return current.get()
    }

}