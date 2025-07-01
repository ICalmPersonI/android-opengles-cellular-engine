package com.calmperson.cellularfield.spatialgrid

import com.calmperson.cellularfield.rule.GameOfLife
import com.calmperson.cellularfield.rule.Rule
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap
import it.unimi.dsi.fastutil.longs.Long2ObjectMap
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import java.util.concurrent.ConcurrentLinkedQueue

class SpatialGridController(chunkSize: Int) {

    companion object {
        private val TAG = SpatialGridController::class.simpleName
    }

    var rule: Rule = GameOfLife(this)

    val buffer: DoubleBuffer = DoubleBuffer(chunkSize)

    private val modificationQueue = ConcurrentLinkedQueue<Array<Cell>>()
    private val cells = Long2ObjectOpenHashMap<Cell>()

    fun update(cells: LongArray) {
        buffer.update(cells)
        /*
        if (modificationQueue.isNotEmpty()) {
            for (cell in mergeModificationQueue()) {
                grid.put(cell.x, cell.y, cell)
            }
        }

         */
    }

    fun start() {
        rule.start()
    }

    fun stop() {
        rule.stop()
    }

    fun scaleDelay(factor: Int) {
        rule.scaleDelay(factor)
    }

    fun addCells(cells: Array<Cell>) {
        modificationQueue.offer(cells)
        if (!rule.isRunning) {
            val merged = mergeModificationQueue()
            val m = buffer.grid.getCells().size
            val n = merged.size
            val result = LongArray(m + n)
            var index = 0
            for (hash in buffer.grid.getCells().keys) {
                result[index++] = hash
            }
            for (cell in merged) {
                if (cell == null) continue
                result[index++] = SpatialGrid.packCoordinates(cell.x, cell.y)
            }
            for (i in index until result.size) {
                result[i] = Long.MAX_VALUE
            }
            update(result)
        }


    }

    fun get(x: Int, y: Int): Boolean = buffer.grid.get(x, y)
    fun getChunk(hash: Long) = buffer.grid.getChunk(hash)
    fun getCells(): Long2BooleanOpenHashMap = buffer.grid.getCells()


    private fun mergeModificationQueue(): Array<Cell?> {
        val m = modificationQueue.size
        val temp = arrayOfNulls<Array<Cell>?>(m)
        var n = 0
        for (i in 0 until m) {
            temp[i] = modificationQueue.poll()
            n += temp[i]?.size ?: 0
        }
        val result = arrayOfNulls<Cell>(n)
        var i = 0
        for (row in 0 until m) {
            for (col in 0 until temp[row]!!.size) {
                result[i++] = temp[row]!![col]
            }
        }
        return result
    }


}