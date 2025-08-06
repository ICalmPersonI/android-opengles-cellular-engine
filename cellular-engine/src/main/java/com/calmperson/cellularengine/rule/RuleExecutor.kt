package com.calmperson.cellularengine.rule

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE
import com.calmperson.cellularengine.StatsTracker
import com.calmperson.cellularengine.contoller.UpdateBuffer
import com.calmperson.cellularengine.contoller.UpdateController
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.rule.gameoflife.ChunkBorderCollector
import com.calmperson.cellularengine.rule.gameoflife.ChunkCollector
import com.calmperson.cellularengine.rule.gameoflife.GameOfLife
import com.calmperson.cellularengine.rule.gameoflife.GameOfLifeController
import com.calmperson.cellularengine.rule.workerpool.WorkItem
import com.calmperson.cellularengine.rule.workerpool.WorkerPool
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

public class RuleExecutor(
    private val coroutineScope: CoroutineScope,
    private val updateController: UpdateController,
    updateBuffer: UpdateBuffer,
) {

    public data class WorkItem(
        val collector: Collector,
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
        private val channel = Channel<com.calmperson.cellularengine.rule.workerpool.WorkItem>(Channel.UNLIMITED)

        init {
            repeat(threadCount) {
                scope.launch(Dispatchers.Default) {
                    for ((collector, currGen, start, end, step, done) in channel) {
                        collector.collect(currGen, start, end, step)
                        done.complete(Unit)
                    }
                }
            }
        }

        public suspend fun submit(
            collector: Collector, currGen: SpatialGrid, start: Int, end: Int, step: Int
        ): Deferred<Unit> {
            val done = CompletableDeferred<Unit>()
            channel.send(WorkItem(collector, currGen, start, end, step, done))
            return done
        }

        public fun close() {
            channel.close()
        }
    }


    public companion object {
        private val TAG = RuleExecutor::class.simpleName
        private val THREAD_COUNT = Runtime.getRuntime().availableProcessors().coerceAtLeast(2);
        private const val BASE_DELAY_DURATION = 10L
    }

    private var job: Job? = null
    private var delayDuration = BASE_DELAY_DURATION

    private val collectors = Array(THREAD_COUNT) { ChunkCollector() }
    private val chunkBorderCollector = ChunkBorderCollector()
    private val controller = GameOfLifeController(updateBuffer)

    //private val rule: Rule = Rule30(updateBuffer)
    //private val ruleExecutor = Array(threadCount + 1) { RuleExecutor1D(rule) }

    private val workerPool = WorkerPool(coroutineScope, THREAD_COUNT)


    private val _isRunning = AtomicBoolean()
    public val isRunning: Boolean
        get() = _isRunning.get()

    public fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {

            while (_isRunning.get()) {
                val currGen = updateController.getCurrentGen()
                val tasks = mutableListOf<Deferred<Unit>>()
                val duration = measureTimeMillis {
                    repeat(threadCount) { index ->
                        val start = -(SPATIAL_GRID_SIZE / 2) + index
                        val end = (SPATIAL_GRID_SIZE / 2)
                        val step = threadCount
                        tasks.add(workerPool.submit(ruleExecutor[index], currGen, start, end, step))
                    }
                    tasks.awaitAll()
                    tasks.clear()


                    borderCandidatesCollector.collect(
                        currGen,
                        -(SPATIAL_GRID_SIZE / 2),
                        SPATIAL_GRID_SIZE / 2
                    )

                    /*
                    ruleExecutor[threadCount].executeChunkBorders(
                        currGen,
                        -(SPATIAL_GRID_SIZE / 2),
                        SPATIAL_GRID_SIZE / 2
                    )

                     */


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