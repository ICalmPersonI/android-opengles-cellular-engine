package com.calmperson.cellularengine.rule

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.contoller.UpdateController
import com.calmperson.cellularengine.rule.workerpool.WorkerPool
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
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


    private val threadCount = Runtime.getRuntime().availableProcessors().coerceAtLeast(4)

    private val helper = RuleHelper()
    private val ruleBuffer = RuleBuffer(threadCount + 1)
    private val rule: Rule = GameOfLife(updateController)

    private val workerPool = WorkerPool(coroutineScope, threadCount, rule)


    private val _isRunning = AtomicBoolean()
    public val isRunning: Boolean
        get() = _isRunning.get()

    public fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {
            while (_isRunning.get()) {
                updateController.clear()
                ruleBuffer.clear()

                val currGen = updateController.getCurrentGen()
                val tasks = mutableListOf<Deferred<Unit>>()
                val duration = measureTimeMillis {
                    repeat(threadCount) { index ->
                        val rs = async {
                            val start = -30 + index
                            val end = 30
                            val step = threadCount
                            helper.collectCandidatesInsideChunk(ruleBuffer.getCandidatesBuffer(index), currGen, start, end, step)
                            rule.step(currGen, ruleBuffer.getCandidatesBuffer(index))
                        }
                        tasks.add(rs)
                    }

                    tasks.awaitAll()

                    helper.collectCandidatesInBorders(ruleBuffer.getCandidatesBuffer(threadCount), currGen)
                    rule.step(currGen, ruleBuffer.getCandidatesBuffer(threadCount))
                }

                Gdx.app.log(TAG, "Gen step took $duration ms.")
                tasks.clear()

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
        //executor.close();
    }
}