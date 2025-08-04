package com.calmperson.cellularengine.rule.workerpool

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.rule.executor.RuleExecutor
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

public class WorkerPool(
    private val scope: CoroutineScope,
    threadCount: Int
) {
    private val channel = Channel<WorkItem>(Channel.UNLIMITED)

    init {
        repeat(threadCount) {
            scope.launch(Dispatchers.Default) {
                for ((ruleExecutor, currGen, start, end, step, done) in channel) {
                    ruleExecutor.executeInnerChunkArea(currGen, start, end, step)
                    done.complete(Unit)
                }
            }
        }
    }

    public suspend fun submit(
        ruleExecutor: RuleExecutor, currGen: SpatialGrid, start: Int, end: Int, step: Int
    ): Deferred<Unit> {
        val done = CompletableDeferred<Unit>()
        channel.send(WorkItem(ruleExecutor, currGen, start, end, step, done))
        return done
    }

    public fun close() {
        channel.close()
    }
}