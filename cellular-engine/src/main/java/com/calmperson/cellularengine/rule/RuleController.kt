package com.calmperson.cellularengine.rule

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE
import com.calmperson.cellularengine.StatsTracker
import com.calmperson.cellularengine.contoller.UpdateBuffer
import com.calmperson.cellularengine.contoller.UpdateController
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.rule.candidateselector.CandidateSelector
import com.calmperson.cellularengine.rule.candidateselector.ChunkBoundarySelector2D
import com.calmperson.cellularengine.rule.candidateselector.IntraChunkSelector2D
import com.calmperson.cellularengine.rule.model.GameOfLife
import com.calmperson.cellularengine.rule.model.Rule
import com.calmperson.cellularengine.rule.ruleexecutor.RuleExecutor
import com.calmperson.cellularengine.rule.ruleexecutor.RuleExecutor2D
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.measureTimeMillis

public class RuleController(
    private val coroutineScope: CoroutineScope,
    private val updateController: UpdateController,
    updateBuffer: UpdateBuffer,
) {

    public data class WorkItem(
        val rule: Rule,
        val executor: RuleExecutor,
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
            rule: Rule, ruleExecutor: RuleExecutor, selector: CandidateSelector,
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
        private val TAG = RuleController::class.simpleName
        private val THREAD_COUNT = Runtime.getRuntime().availableProcessors().coerceAtLeast(2)
        private const val BASE_DELAY_DURATION = 10L
    }

    private var job: Job? = null
    private var delayDuration = BASE_DELAY_DURATION

    private val rule = GameOfLife(updateBuffer)
    private val ruleExecutor = RuleExecutor2D()
    private val intraChunkSelectors = Array(THREAD_COUNT) { IntraChunkSelector2D() }
    private val chunkBoundarySelector = ChunkBoundarySelector2D()


    private val _isRunning = AtomicBoolean()
    public val isRunning: Boolean
        get() = _isRunning.get()

    private val workerPool = WorkerPool(coroutineScope, THREAD_COUNT)

    public fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {

            while (_isRunning.get()) {
                val currGen = updateController.getCurrentGen()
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

                StatsTracker.emit(currGen.statistic)
                Gdx.app.log(TAG, "Gen step took $duration ms.")

                updateController.update()
                delay(delayDuration)
            }
        }
    }


    public fun stop() {
        _isRunning.set(false)
        job?.cancel()
    }

    public fun scaleDelay(factor: Int) {
        delayDuration = BASE_DELAY_DURATION * factor
    }

    public fun clear() {
        _isRunning.set(false)
        job?.cancel()
        workerPool.close()
    }
}