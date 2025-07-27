package com.calmperson.cellularengine.rule

import com.calmperson.cellularengine.contoller.UpdateController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.min

public class RuleExecutor(
    private val coroutineScope: CoroutineScope,
    private val updateController: UpdateController,
) {


    public companion object {
        private const val BASE_DELAY_DURATION = 10L
        private const val ASYNC_NUMBER = 500
    }

    private var job: Job? = null
    private var delayDuration = BASE_DELAY_DURATION


    private val ruleBuffer = RuleBuffer(ASYNC_NUMBER)
    private val rule: Rule = GameOfLife(ruleBuffer)


    private val _isRunning = AtomicBoolean()
    public val isRunning: Boolean
        get() = _isRunning.get()

    //private val numThreads = Runtime.getRuntime().availableProcessors()
    //private val executor = Executors.newFixedThreadPool(numThreads)

    public fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {
            while (_isRunning.get()) {

                val currGen = updateController.getCurrent()
                val keys = currGen.chunkKeys
                val size = keys.size
                val tileSize = keys.size / 16

                val tasks = mutableListOf<Deferred<Unit>>()
                var bufferIndex = 0
                for (start in 0 until size step tileSize) {
                    val end = min(start + tileSize, size)
                    tasks.add(
                        async {
                            rule.step(keys, start, end, currGen, bufferIndex++)
                        }
                    )
                }
                tasks.awaitAll()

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