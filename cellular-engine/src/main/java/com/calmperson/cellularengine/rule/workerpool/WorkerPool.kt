package com.calmperson.cellularengine.rule.workerpool

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.rule.Rule
import it.unimi.dsi.fastutil.longs.LongArrayList
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

public class WorkerPool(
    private val scope: CoroutineScope,
    parallelism: Int,
    private val rule: Rule
) {
    private val channel = Channel<WorkItem>(Channel.UNLIMITED)

    init {
        repeat(parallelism) {
            scope.launch(Dispatchers.Default) {
                for (task in channel) {
                   // rule.step(task.keys, task.start, task.end, task.currGen, task.index)
                    task.done.complete(Unit)
                }
            }
        }
    }

    public suspend fun submit(
        keys: LongArrayList,
        start: Int,
        end: Int,
        currGen: SpatialGrid,
        index: Int
    ): Deferred<Unit> {
        val done = CompletableDeferred<Unit>()
        channel.send(WorkItem(keys, start, end, currGen, index, done))
        return done
    }
}