package com.calmperson.cellularengine.domain.engine.line

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.domain.engine.RuleController
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.domain.engine.line.rule.Rule184
import com.calmperson.cellularengine.domain.simulation.socket.SimulationInSocket
import com.calmperson.cellularengine.domain.simulation.socket.SimulationOutSocket
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.measureTimeMillis

public class LineRuleController(
    private val coroutineScope: CoroutineScope,
    tripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, MutableSpatialGrid>,
    leftSocket: SimulationOutSocket, topSocket: SimulationOutSocket,
    rightSocket: SimulationOutSocket, bottomSocket: SimulationOutSocket,
    leftInSocket: SimulationInSocket, topInSocket: SimulationInSocket,
    rightInSocket: SimulationInSocket, bottomInSocket: SimulationInSocket,
    chunkSize: Int,
) : RuleController(
    tripleBuffer,
    leftSocket, topSocket,
    rightSocket, bottomSocket,
    leftInSocket, topInSocket,
    rightInSocket, bottomInSocket
) {

    public companion object {
        private val TAG = LineRuleController::class.simpleName
    }

    private val rule = Rule184().apply { setBuffer(tripleBuffer.back) }
    private val selector = LineCandidateSelector()
    private val lineRuleExecutor = LineRuleExecutor()

    override fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {
            while (_isRunning.get()) {
                tripleBuffer.back.clear(false)

                val currGen = tripleBuffer.getCurrentReadBuffer()
                val duration = measureTimeMillis {
                    lineRuleExecutor.execute(rule, currGen, selector)
                }
                Gdx.app.log(TAG, "Gen step took $duration ms.")

                tripleBuffer.update()
                delay(delayDuration)
            }
        }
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
