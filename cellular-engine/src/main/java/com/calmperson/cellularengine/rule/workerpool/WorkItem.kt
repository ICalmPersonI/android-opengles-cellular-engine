package com.calmperson.cellularengine.rule.workerpool

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import kotlinx.coroutines.CompletableDeferred

public data class WorkItem(
    val keys: LongArray,
    val start: Int,
    val end: Int,
    val currGen: SpatialGrid,
    val index: Int,
    val done: CompletableDeferred<Unit>
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as WorkItem

        if (start != other.start) return false
        if (end != other.end) return false
        if (index != other.index) return false
        if (!keys.contentEquals(other.keys)) return false
        if (currGen != other.currGen) return false
        if (done != other.done) return false

        return true
    }

    override fun hashCode(): Int {
        var result = start
        result = 31 * result + end
        result = 31 * result + index
        result = 31 * result + keys.contentHashCode()
        result = 31 * result + currGen.hashCode()
        result = 31 * result + done.hashCode()
        return result
    }
}