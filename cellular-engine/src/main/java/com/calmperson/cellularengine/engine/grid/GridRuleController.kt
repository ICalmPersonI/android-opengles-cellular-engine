package com.calmperson.cellularengine.engine.grid

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE
import com.calmperson.cellularengine.StatsTracker
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.engine.core.RuleController
import com.calmperson.cellularengine.engine.core.CandidateSelector
import com.calmperson.cellularengine.engine.core.UpdateBuffer
import com.calmperson.cellularengine.engine.core.UpdateBufferController
import com.calmperson.cellularengine.engine.grid.neighborhood.Moore
import com.calmperson.cellularengine.engine.grid.rule.GameOfLife
import com.calmperson.cellularengine.engine.grid.rule.GridRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.measureTimeMillis

public class GridRuleController(
    private val coroutineScope: CoroutineScope,
    private val updateController: UpdateBufferController,
    private val updateBuffer: UpdateBuffer,
) : RuleController() {

    public data class WorkItem(
        val rule: GridRule,
        val executor: GridRuleExecutor,
        val selector: CandidateSelector,
        val currGen: SpatialGrid,
        val start: Int,
        val end: Int,
        val step: Int,
        val done: CompletableDeferred<Unit>
    )

    public inner class WorkerPool(
        private val scope: CoroutineScope,
        threadCount: Int
    ) {
        private val channel = Channel<WorkItem>(Channel.UNLIMITED)

        init {
            repeat(threadCount) {
                scope.launch(Dispatchers.Default) {
                    for ((rule, executor, selector, currGen, start, end, step, done) in channel) {
                        executor.executeIntraChunks(rule, currGen, selector, start, end, step)
                        done.complete(Unit)
                    }
                }
            }
        }

        public suspend fun submit(
            rule: GridRule, ruleExecutor: GridRuleExecutor, selector: CandidateSelector,
            currGen: SpatialGrid, start: Int, end: Int, step: Int
        ): Deferred<Unit> {
            val done = CompletableDeferred<Unit>()
            channel.send(WorkItem(rule, ruleExecutor, selector, currGen, start, end, step, done))
            return done
        }

        public fun close() {
            channel.close()
        }
    }


    public companion object {
        private val TAG = GridRuleController::class.simpleName
        private val THREAD_COUNT = Runtime.getRuntime().availableProcessors().coerceAtLeast(2)
    }

    private val rule = GameOfLife(updateBuffer)
    private val ruleExecutor = GridRuleExecutor()
    private val intraChunkSelectors = Array(THREAD_COUNT) { GridIntraChunkSelector(Moore.neighborhood) }
    private val chunkBoundarySelector = GridChunkBoundarySelector(Moore.neighborhood)


    private val workerPool = WorkerPool(coroutineScope, THREAD_COUNT)

    public override fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {

            while (_isRunning.get()) {
                val currGen = updateController.currentGen
                val tasks = mutableListOf<Deferred<Unit>>()
                val duration = measureTimeMillis {
                    repeat(THREAD_COUNT) { index ->
                        val start = -(SPATIAL_GRID_SIZE / 2) + index
                        val end = (SPATIAL_GRID_SIZE / 2)
                        val step = THREAD_COUNT
                        tasks.add(
                            workerPool.submit(
                                rule, ruleExecutor, intraChunkSelectors[index], currGen,
                                start, end, step
                            )
                        )
                    }
                    tasks.awaitAll()
                    tasks.clear()

                    ruleExecutor.executeChunkBoundary(
                        rule, currGen, chunkBoundarySelector,
                        -(SPATIAL_GRID_SIZE / 2),
                        SPATIAL_GRID_SIZE / 2
                    )


                }

                Gdx.app.log(TAG, "Gen step took $duration ms.")

                updateController.update()
                StatsTracker.emit(updateController.currentGen.summaryStatistic())
                updateBuffer.clear(true)
                delay(delayDuration)
            }
        }
    }


    public override fun clear() {
        _isRunning.set(false)
        job?.cancel()
        workerPool.close()
    }
}