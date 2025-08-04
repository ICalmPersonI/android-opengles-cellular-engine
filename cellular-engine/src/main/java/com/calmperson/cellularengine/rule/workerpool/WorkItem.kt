package com.calmperson.cellularengine.rule.workerpool

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.rule.executor.RuleExecutor
import kotlinx.coroutines.CompletableDeferred

public data class WorkItem(
    val ruleExecutor: RuleExecutor,
    val currGen: SpatialGrid,
    val start: Int,
    val end: Int,
    val step: Int,
    val done: CompletableDeferred<Unit>
)