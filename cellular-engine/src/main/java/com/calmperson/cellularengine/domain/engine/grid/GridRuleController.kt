package com.calmperson.cellularengine.domain.engine.grid

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.StatsTracker
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.domain.engine.core.RuleController
import com.calmperson.cellularengine.domain.engine.core.CandidateSelector
import com.calmperson.cellularengine.domain.engine.core.UpdateBuffer
import com.calmperson.cellularengine.domain.engine.core.UpdateBufferController
import com.calmperson.cellularengine.domain.engine.grid.rule.GameOfLife
import com.calmperson.cellularengine.domain.engine.grid.rule.GridRule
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
    private val gridWidth: Int,
    private val gridHeight: Int,
    private val chunkSize: Int
) : RuleController() {

    public data class WorkItem(
        val rule: GridRule,
        val executor: GridRuleExecutor,
        val selector: CandidateSelector,
        val currGen: SpatialGrid,
        val startX: Int, val endX: Int, val stepX: Int,
        val startY: Int, val endY: Int,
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
                    for ((rule, executor, selector, currGen, startX, endX, stepX, startY, endY, done) in channel) {
                        executor.executeIntraChunks(
                            rule, currGen, selector,
                            startX, endX, stepX,
                            startY, endY
                        )
                        done.complete(Unit)
                    }
                }
            }
        }

        public suspend fun submit(
            rule: GridRule, ruleExecutor: GridRuleExecutor, selector: CandidateSelector,
            currGen: SpatialGrid,
            startX: Int, endX: Int, stepX: Int,
            startY: Int, endY: Int,
        ): Deferred<Unit> {
            val done = CompletableDeferred<Unit>()
            channel.send(WorkItem(
                rule, ruleExecutor, selector, currGen,
                startX, endX, stepX,
                startY, endY,
                done
            ))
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
    private val intraChunkSelectors = Array(THREAD_COUNT) { GridIntraChunkSelector(rule.neighborhood, chunkSize) }
    private val chunkBoundarySelector = GridChunkBoundarySelector(rule.neighborhood, gridWidth, gridHeight, chunkSize)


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
                        val startX = -(gridWidth / 2) + index
                        val endX = (gridWidth / 2)
                        val stepX = THREAD_COUNT
                        val startY = -(gridHeight / 2)
                        val endY = gridHeight / 2
                        tasks.add(
                            workerPool.submit(
                                rule, ruleExecutor, intraChunkSelectors[index], currGen,
                                startX, endX, stepX,
                                startY, endY
                            )
                        )
                    }
                    tasks.awaitAll()
                    tasks.clear()

                    ruleExecutor.executeChunkBoundary(
                        rule, currGen, chunkBoundarySelector,
                        -(gridWidth / 2), gridWidth / 2,
                        -(gridHeight / 2), gridHeight / 2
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