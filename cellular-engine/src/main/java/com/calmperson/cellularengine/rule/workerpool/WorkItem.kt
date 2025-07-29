package com.calmperson.cellularengine.rule.workerpool

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import it.unimi.dsi.fastutil.longs.LongArrayList
import kotlinx.coroutines.CompletableDeferred

public data class WorkItem(
    val keys: LongArrayList,
    val start: Int,
    val end: Int,
    val currGen: SpatialGrid,
    val index: Int,
    val done: CompletableDeferred<Unit>
) {

}