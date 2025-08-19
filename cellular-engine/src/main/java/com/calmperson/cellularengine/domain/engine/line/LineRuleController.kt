package com.calmperson.cellularengine.domain.engine.line

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.domain.doublebuffer.ThreadSafeDoubleBuffer
import com.calmperson.cellularengine.domain.engine.RuleController
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.domain.engine.line.rule.Rule184
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.measureTimeMillis

public class LineRuleController(
    private val coroutineScope: CoroutineScope,
    private val doubleBuffer: ThreadSafeDoubleBuffer<SpatialGrid, MutableSpatialGrid>,
    private val gridSize: Int,
    chunkSize: Int
) : RuleController() {

    public companion object {
        private val TAG = LineRuleController::class.simpleName
    }

    private val rule = Rule184()
    private val selector = LineCandidateSelector(gridSize, chunkSize)
    private val lineRuleExecutor = LineRuleExecutor()

    override fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {
            while (_isRunning.get()) {
                if (!doubleBuffer.isReadyToUpdate()) continue

                doubleBuffer.getPendingBuffer().clear(false)
                rule.setBuffer(doubleBuffer.getPendingBuffer())

                next()
                delay(delayDuration)
            }
        }
    }

    private fun next() {
        val currGen = doubleBuffer.getActiveBuffer()
        val duration = measureTimeMillis {
            val start = -(gridSize / 2)
            val end = (gridSize / 2)
            lineRuleExecutor.execute(rule, currGen, selector, start, end)
        }

        Gdx.app.log(TAG, "Gen step took $duration ms.")

        doubleBuffer.update()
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
