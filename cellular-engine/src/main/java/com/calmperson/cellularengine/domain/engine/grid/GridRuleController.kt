package com.calmperson.cellularengine.domain.engine.grid

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.domain.doublebuffer.ThreadSafeDoubleBuffer
import com.calmperson.cellularengine.domain.engine.RuleController
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.domain.engine.grid.rule.GameOfLife
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.measureTimeMillis

public class GridRuleController(
    private val coroutineScope: CoroutineScope,
    private val doubleBuffer: ThreadSafeDoubleBuffer<SpatialGrid, MutableSpatialGrid>,
    chunkSize: Int
) : RuleController() {

    public companion object {
        private val TAG = GridRuleController::class.simpleName
    }

    private val rule = GameOfLife()
    private val ruleExecutor = GridRuleExecutor()
    private val candidateSelector = GridCandidateSelector(
        rule.neighborhood, chunkSize,
        doubleBuffer.getActiveBuffer().totalWidth,
        doubleBuffer.getActiveBuffer().totalHeight
    )

    public override fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {

            while (_isRunning.get()) {
                if (!doubleBuffer.isReadyToUpdate()) continue

                doubleBuffer.getPendingBuffer().clear(true)
                rule.setBuffer(doubleBuffer.getPendingBuffer())

                val currGen = doubleBuffer.getActiveBuffer()
                val duration = measureTimeMillis {
                    ruleExecutor.execute(rule, currGen, candidateSelector)
                }
                Gdx.app.log(TAG, "Gen step took $duration ms.")

                doubleBuffer.update()
                delay(delayDuration)
            }
        }
    }


    public override fun clear() {
        _isRunning.set(false)
        job?.cancel()
    }
}