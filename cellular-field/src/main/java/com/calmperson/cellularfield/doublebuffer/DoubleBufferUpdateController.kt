package com.calmperson.cellularfield.doublebuffer

import com.calmperson.cellularfield.field.CellDataHolder
import com.calmperson.cellularfield.spatialgrid.SpatialHash.packCoordinates
import java.util.concurrent.ConcurrentLinkedQueue

class DoubleBufferUpdateController(
    val buffer: DoubleBuffer
) {

    private val modificationQueue = ConcurrentLinkedQueue<List<Pair<Int, Int>>>()

    fun update(cells: LongArray) {
        if (modificationQueue.isNotEmpty()) {
            buffer.update(cells + mergeModificationQueue())
        } else {
            buffer.update(cells)
        }
    }

    fun addCells(cellData: List<Pair<Int, Int>>, updateImmediately: Boolean = false) {
        modificationQueue.offer(cellData)
        if (updateImmediately) {
            val merged = mergeModificationQueue()
            val m = buffer.currentGrid.getCells().size
            val n = merged.size
            val result = LongArray(m + n)
            var index = 0
            for (hash in buffer.currentGrid.getCells().keys) {
                result[index++] = hash
            }
            for (hash in merged) {
                if (hash == Long.MAX_VALUE) continue
                result[index++] = hash
            }
            for (i in index until result.size) {
                result[i] = Long.MAX_VALUE
            }
            update(result)
        }


    }

    private fun mergeModificationQueue(): LongArray {
        val m = modificationQueue.size
        val temp = arrayOfNulls<List<Pair<Int, Int>>>(m)
        var n = 0
        for (i in 0 until m) {
            temp[i] = modificationQueue.poll()
            n += temp[i]?.size ?: 0
        }
        val result = LongArray(n)
        var i = 0
        for (row in 0 until m) {
            for (col in 0 until temp[row]!!.size) {
                val (x, y) = temp[row]!![col]
                result[i++] = packCoordinates(x, y)
            }
        }
        return result
    }

}