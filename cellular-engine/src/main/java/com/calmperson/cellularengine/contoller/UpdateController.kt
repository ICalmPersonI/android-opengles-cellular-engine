package com.calmperson.cellularengine.contoller

import com.calmperson.cellularengine.Constants.DEAD_CELL
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer
import com.calmperson.cellularengine.rule.RuleBuffer
import it.unimi.dsi.fastutil.objects.ObjectArrayList
import java.util.concurrent.ConcurrentLinkedQueue
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.system.measureTimeMillis

public class UpdateController(
    private val doubleBuffer: DoubleBuffer<MutableSpatialGrid>,
    private val ruleBuffer: RuleBuffer
) {

    public companion object {
        private val TAG = UpdateController::class.simpleName
    }

    private val queue = ConcurrentLinkedQueue<ObjectArrayList<PendingCell>>()

    init {
        val duration = measureTimeMillis {
            val curr = doubleBuffer.getActive()
            for (x in -3000..3000) {
                for (y in -3000..3000) {

                    val r = sqrt((x * x + y * y).toDouble())
                    val angle = atan2(y.toDouble(), x.toDouble())
                    val value = sin(r / 20 + cos(angle * 3))
                    if (value > 0.9) {
                        curr.put(x, y, DEFAULT_CELL_STATE)
                    }

                }
            }
        }
        System.err.println("Spatial Grid filling took $duration ms.")

    }

    public fun update() {
        val pendingBuffer = doubleBuffer.getPendingBuffer()
        pendingBuffer.replace(doubleBuffer.getActive().chunks, ruleBuffer.chunks)
        if (queue.isNotEmpty()) {
            for (cell in queue.merge()) {
                if (cell.state == null) {
                    //Remove cell
                    pendingBuffer.put(cell.x, cell.y, DEAD_CELL)
                    continue
                }
                pendingBuffer.put(cell.x, cell.y, cell.state)
            }
        }
        doubleBuffer.swap()
        ruleBuffer.clear()
    }

    public fun addToQueue(arr: ObjectArrayList<PendingCell>) {
        queue.offer(arr)
    }

    public fun getCurrentGen(): SpatialGrid {
        return doubleBuffer.getActive()
    }

    public fun copyFromActiveToPendingBuffer() {
        doubleBuffer.getActive().copyTo(doubleBuffer.getPendingBuffer().chunks)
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