package com.calmperson.cellularengine.contoller

import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.rule.RuleExecutor
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.abs

public class CellularEngineController(
    private val spatialGridDoubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    coroutineScope: CoroutineScope
) : UpdateController {

    private val modificationQueue = ConcurrentLinkedQueue<ObjectArrayList<PendingCell>>()
    private var ruleExecutor = RuleExecutor(coroutineScope, this)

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
        ruleExecutor.start()
    }

    public fun stop() {
        ruleExecutor.stop()
    }

    public fun scaleUpdateRate(scaleFactor: Int) {
        ruleExecutor.scaleDelay(scaleFactor)
    }

    public fun isRunning(): Boolean {
        return ruleExecutor.isRunning
    }

    public fun addCells(
        start: Int, top: Int, end: Int, bottom: Int, cellData: Short = DEFAULT_CELL_STATE
    ) {
        val list = ObjectArrayList<PendingCell>(abs(end - start) * abs(bottom - end))
        for (x in start..end) {
            for (y in top..bottom) {
                list.add(PendingCell(x, y, cellData))
            }
        }
        modificationQueue.offer(list)
        if (!ruleExecutor.isRunning) {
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
        if (!ruleExecutor.isRunning) {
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

    public fun clear() {
        ruleExecutor.clear();
    }


}