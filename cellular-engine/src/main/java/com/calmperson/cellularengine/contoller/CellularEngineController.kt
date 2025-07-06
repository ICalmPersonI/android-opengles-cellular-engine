package com.calmperson.cellularengine.contoller

import com.badlogic.gdx.graphics.Color
import com.calmperson.cellularengine.celldataholder.CellData
import com.calmperson.cellularengine.celldataholder.MutableCellDataHolder
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.rule.GameOfLife
import com.calmperson.cellularengine.rule.Rule
import com.calmperson.cellularengine.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.spatialgrid.SpatialHash.packCoordinates
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.abs

class CellularEngineController(
    private val spatialGridDoubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    private val cellDataHolderDoubleBuffer: DoubleBuffer<MutableCellDataHolder>,
    coroutineScope: CoroutineScope
) : UpdateController {

    companion object {
        private val DEFAULT_CELL_SATE = CellData(Color.WHITE, 0)
    }

    private val modificationQueue = ConcurrentLinkedQueue<ObjectArrayList<PendingCell>>()
    private var rule: Rule = GameOfLife(this, coroutineScope)

    override fun update(hashes: LongArray) {
        if (modificationQueue.isNotEmpty()) {
            val merged = mergeModificationQueue(hashes)
            spatialGridDoubleBuffer.update(merged)
            cellDataHolderDoubleBuffer.update(merged)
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

    fun addCells(start: Int, top: Int, end: Int, bottom: Int, cellData: CellData = DEFAULT_CELL_SATE) {
        val list = ObjectArrayList<PendingCell>(abs(end - start) * abs(bottom - end))
        for (x in start..end) {
            for (y in top..bottom) {
                list.add(PendingCell(packCoordinates(x, y), cellData))
            }
        }
        modificationQueue.offer(list)
        if (!rule.isRunning) {
            update(
                spatialGridDoubleBuffer.getCurrent().getCells().keys.toLongArray()
            )
        }
    }

    fun removeCells(start: Int, top: Int, end: Int, bottom: Int) {
        val list = ObjectArrayList<PendingCell>(abs(end - start) * abs(bottom - end))
        for (x in start..end) {
            for (y in top..bottom) {
                list.add(PendingCell(packCoordinates(x, y), null, true))
            }
        }
        modificationQueue.offer(list)
        if (!rule.isRunning) {
            update(
                spatialGridDoubleBuffer.getCurrent().getCells().keys.toLongArray()
            )
        }
    }

    private fun mergeModificationQueue(hashes: LongArray): Long2ObjectOpenHashMap<CellData?> {
        val m = modificationQueue.size
        val lists = ObjectArrayList<List<PendingCell>>(m)
        for (i in 0 until m) {
            val list = modificationQueue.poll()
            if (list == null) continue
            lists.add(list)
        }

        val result = Long2ObjectOpenHashMap<CellData?>()
        for (hash in hashes) {
            result.put(hash, cellDataHolderDoubleBuffer.getCurrent().get(hash))
        }

        for (i in 0 until m) {
            for (j in 0 until lists[i].size) {
                val cell = lists[i][j]
                result.put(cell.hash, if (cell.shouldRemove) null else cell.data)
            }
        }

        return result
    }

    private class PendingCell(
        val hash: Long,
        val data: CellData?,
        val shouldRemove: Boolean = false
    )

}