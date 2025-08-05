package com.calmperson.cellularengine.rule

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE
import com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE
import com.calmperson.cellularengine.StatsTracker
import com.calmperson.cellularengine.contoller.UpdateBuffer
import com.calmperson.cellularengine.contoller.UpdateController
import com.calmperson.cellularengine.rule.executor.RuleExecutor1D
import com.calmperson.cellularengine.rule.executor.RuleExecutor2D
import com.calmperson.cellularengine.rule.workerpool.WorkerPool
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.measureTimeMillis

public class RuleController(
    private val coroutineScope: CoroutineScope,
    private val updateController: UpdateController,
    updateBuffer: UpdateBuffer,
) {


    public companion object {
        private val TAG = RuleController::class.simpleName
        private const val BASE_DELAY_DURATION = 10L
    }

    private var job: Job? = null
    private var delayDuration = BASE_DELAY_DURATION


    private val threadCount = Runtime.getRuntime().availableProcessors().coerceAtLeast(2)

    private val rule: Rule = GameOfLife(updateBuffer)
    private val ruleExecutor = Array(threadCount + 1) { RuleExecutor2D(rule) }

    //private val rule: Rule = Rule30(updateBuffer)
    //private val ruleExecutor = Array(threadCount + 1) { RuleExecutor1D(rule) }

    private val workerPool = WorkerPool(coroutineScope, threadCount)


    private val _isRunning = AtomicBoolean()
    public val isRunning: Boolean
        get() = _isRunning.get()

    public fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {

            StatsTracker.broadcaster.onEach {
                Gdx.app.log(TAG, "Alive cells ${it[DEFAULT_CELL_STATE.toInt()]}.")
            }.launchIn(this)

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

                    ruleExecutor[threadCount].executeChunkBorders(
                        currGen,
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