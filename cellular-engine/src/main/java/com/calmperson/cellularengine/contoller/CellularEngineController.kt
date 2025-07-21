package com.calmperson.cellularengine.contoller

import com.badlogic.gdx.graphics.Color
import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.data.celldataholder.CellData
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.rule.GameOfLife
import com.calmperson.cellularengine.rule.Rule
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.abs

public class CellularEngineController(
    private val spatialGridDoubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    coroutineScope: CoroutineScope
) : UpdateController {

    public companion object {
        private val DEFAULT_CELL_SATE = CellData(Color.WHITE, 0, 0, 0, 0)
    }

    private val modificationQueue = ConcurrentLinkedQueue<ObjectArrayList<PendingCell>>()
    private var rule: Rule = GameOfLife(this, coroutineScope, CHUNK_SIZE)

    override fun update(grid: SpatialGrid) {
        if (modificationQueue.isNotEmpty()) {
            val merged = modificationQueue.merge()
            spatialGridDoubleBuffer.update(grid as MutableSpatialGrid, merged)
        } else {
            spatialGridDoubleBuffer.update(grid as MutableSpatialGrid)
        }
    }

    override fun getCurrent(): SpatialGrid = spatialGridDoubleBuffer.get()

    public fun start() {
        rule.start()
    }

    public fun stop() {
        rule.stop()
    }

    public fun scaleUpdateRate(scaleFactor: Int) {
        rule.scaleDelay(scaleFactor)
    }

    public fun isRunning(): Boolean {
        return rule.isRunning
    }

    public fun addCells(start: Int, top: Int, end: Int, bottom: Int, cellData: CellData = DEFAULT_CELL_SATE) {
        val list = ObjectArrayList<PendingCell>(abs(end - start) * abs(bottom - end))
        for (x in start..end) {
            for (y in top..bottom) {
                list.add(PendingCell(x, y, cellData))
            }
        }
        modificationQueue.offer(list)
        if (!rule.isRunning) {
            update(
                spatialGridDoubleBuffer.get()
            )
        }
    }

    public fun removeCells(start: Int, top: Int, end: Int, bottom: Int) {
        val list = ObjectArrayList<PendingCell>(abs(end - start) * abs(bottom - end))
        for (x in start..end) {
            for (y in top..bottom) {
                list.add(PendingCell(x, y, null))
            }
        }
        modificationQueue.offer(list)
        if (!rule.isRunning) {
            update(
                spatialGridDoubleBuffer.get()
            )
        }
    }

    private fun ConcurrentLinkedQueue<ObjectArrayList<PendingCell>>.merge(): ObjectArrayList<PendingCell> {
        val m = this.size
        val lists = ObjectArrayList<ObjectArrayList<PendingCell>>(m)
        for (i in 0 until m) {
            val list = this.poll()
            if (list == null) continue
            lists.add(list)
        }

        val res = ObjectArrayList<PendingCell>()
        for (i in 0 until m) {
            for (j in 0 until lists[i].size) {
                res.add(lists[i][j])
            }
        }

        return res
    }


}