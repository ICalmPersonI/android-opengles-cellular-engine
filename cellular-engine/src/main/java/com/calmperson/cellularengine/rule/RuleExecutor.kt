package com.calmperson.cellularengine.rule

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.contoller.UpdateController
import com.calmperson.cellularengine.rule.workerpool.WorkerPool
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.max
import kotlin.math.min
import kotlin.system.measureTimeMillis

public class RuleExecutor(
    private val coroutineScope: CoroutineScope,
    private val updateController: UpdateController,
) {


    public companion object {
        private val TAG = RuleExecutor::class.simpleName
        private const val BASE_DELAY_DURATION = 10L
    }

    private var job: Job? = null
    private var delayDuration = BASE_DELAY_DURATION


    private val threads = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
    private val workerCount = threads * 4

    private val ruleBuffer = RuleBuffer(workerCount + 1)
    private val rule: Rule = GameOfLife(ruleBuffer)

    private val workerPool = WorkerPool(coroutineScope, workerCount, rule)


    private val _isRunning = AtomicBoolean()
    public val isRunning: Boolean
        get() = _isRunning.get()

    public fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {
            while (_isRunning.get()) {

                val currGen = updateController.getCurrent()
                val keys = currGen.chunkKeys
                val size = keys.size
                val tileSize = max(1, keys.size / workerCount)

                val tasks = mutableListOf<Deferred<Unit>>()
                var tileId = 0
                for (start in 0 until size step tileSize) {
                    val end = min(start + tileSize, size)
                    tasks += workerPool.submit(keys, start, end, currGen, tileId++)
                }
                val duration = measureTimeMillis {
                    tasks.awaitAll()
                }
                Gdx.app.log(TAG, "Gen step took $duration ms.")
                tasks.clear()

                update()
                ruleBuffer.clear()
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

    public fun update() {
        updateController.update(ruleBuffer.nextGenBuffer)
    }

    public fun clear() {
        _isRunning.set(false)
        job?.cancel()
        //executor.close();
    }
}