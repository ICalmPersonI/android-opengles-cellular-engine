package com.calmperson.cellularengine.domain.engine.line

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.StatsTracker
import com.calmperson.cellularengine.domain.engine.core.RuleController
import com.calmperson.cellularengine.domain.engine.core.UpdateBuffer
import com.calmperson.cellularengine.domain.engine.core.UpdateBufferController
import com.calmperson.cellularengine.domain.engine.line.rule.Rule184
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.measureTimeMillis

public class LineRuleController(
    private val coroutineScope: CoroutineScope,
    private val updateController: UpdateBufferController,
    private val updateBuffer: UpdateBuffer,
    private val gridSize: Int,
    chunkSize: Int
) : RuleController() {

    public companion object {
        private val TAG = LineRuleController::class.simpleName
    }

    private val rule = Rule184(updateBuffer)
    private val selector = LineCandidateSelector(gridSize, chunkSize)
    private val lineRuleExecutor = LineRuleExecutor()

    override fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {
            while (_isRunning.get()) {
                next()
                delay(delayDuration)
            }
        }
    }

    private fun next() {
        val currGen = updateController.currentGen
        val duration = measureTimeMillis {
            val start = -(gridSize / 2)
            val end = (gridSize / 2)
            lineRuleExecutor.execute(rule, currGen, selector, start, end)
        }

        Gdx.app.log(TAG, "Gen step took $duration ms.")

        updateController.update()
        StatsTracker.emit(currGen.summaryStatistic())
        updateBuffer.clear(false)
    }

    public fun setStartPoint(startX: Int, startY: Int, direction: Direction) {
        lineRuleExecutor.setStartPoint(startX, startY)
        lineRuleExecutor.setDirection(direction)
    }

    override fun clear() {
        _isRunning.set(false)
        job?.cancel()
    }

}
