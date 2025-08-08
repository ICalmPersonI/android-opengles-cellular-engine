package com.calmperson.cellularengine.engine.line

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE
import com.calmperson.cellularengine.StatsTracker
import com.calmperson.cellularengine.engine.core.RuleController
import com.calmperson.cellularengine.engine.core.UpdateBuffer
import com.calmperson.cellularengine.engine.line.rule.Rule184
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.measureTimeMillis

public class LineRuleController(
    private val coroutineScope: CoroutineScope,
    private val updateController: LineUpdateBufferController,
    updateBuffer: UpdateBuffer
) : RuleController() {

    public companion object {
        private val TAG = LineRuleController::class.simpleName
    }

    private val rule = Rule184(updateBuffer)
    private val selector = LineCandidateSelector()
    private val lineRuleExecutor = LineRuleExecutor()

    override fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {
            while (_isRunning.get()) {
                val currGen = updateController.currentGen
                val duration = measureTimeMillis {
                    val start = -(SPATIAL_GRID_SIZE / 2)
                    val end = (SPATIAL_GRID_SIZE / 2)
                    lineRuleExecutor.execute(rule, currGen, selector, start, end, updateController.worldY)
                }

                Gdx.app.log(TAG, "Gen step took $duration ms.")

                updateController.update()
                StatsTracker.emit(currGen.summaryStatistic())
                delay(delayDuration)
            }
        }
    }

    override fun clear() {
        _isRunning.set(false)
        job?.cancel()
    }

}
