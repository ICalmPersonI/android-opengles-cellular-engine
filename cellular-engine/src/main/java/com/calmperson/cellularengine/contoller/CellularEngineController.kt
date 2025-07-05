package com.calmperson.cellularengine.contoller

import com.calmperson.cellularengine.celldataholder.CellData
import com.calmperson.cellularengine.celldataholder.MutableCellDataHolder
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.rule.GameOfLife
import com.calmperson.cellularengine.rule.Rule
import com.calmperson.cellularengine.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.spatialgrid.SpatialHash
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.ConcurrentLinkedQueue

class CellularEngineController(
    private val spatialGridDoubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    private val cellDataHolderDoubleBuffer: DoubleBuffer<MutableCellDataHolder>,
    coroutineScope: CoroutineScope
) : UpdateController {

    private val modificationQueue = ConcurrentLinkedQueue<List<Triple<Int, Int, CellData>>>()
    private var rule: Rule = GameOfLife(this, coroutineScope)

    override fun update(hashes: LongArray) {
        if (modificationQueue.isNotEmpty()) {
            val arr = hashes + mergeModificationQueue()
            spatialGridDoubleBuffer.update(arr)
            cellDataHolderDoubleBuffer.update(arr)
        } else {
            spatialGridDoubleBuffer.update(hashes)
            cellDataHolderDoubleBuffer.update(hashes)
        }
    }

    override fun getCells(): Long2BooleanOpenHashMap = spatialGridDoubleBuffer.getCurrent().getCells()

    fun start() {
        rule.start()
    }

    fun stop() {
        rule.stop()
    }

    fun scaleUpdateRate(scaleFactor: Int) {
        rule.scaleDelay(scaleFactor)
    }

    fun isRunning(): Boolean {
        return rule.isRunning
    }

    fun addCells(cellData: List<Triple<Int, Int, CellData>>) {
        modificationQueue.offer(cellData)
        if (!rule.isRunning) {
            val merged = mergeModificationQueue()
            val m = spatialGridDoubleBuffer.getCurrent().getCells().size
            val n = merged.size
            val result = LongArray(m + n)
            var index = 0
            for (hash in spatialGridDoubleBuffer.getCurrent().getCells().keys) {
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
        val temp = arrayOfNulls<List<Triple<Int, Int, CellData>>>(m)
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
                result[i++] = SpatialHash.packCoordinates(x, y)
            }
        }
        return result
    }

}