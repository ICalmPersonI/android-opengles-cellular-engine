package com.calmperson.cellularengine.domain.engine.grid

import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.domain.engine.RuleController
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.domain.engine.grid.rule.GameOfLife
import com.calmperson.cellularengine.domain.simulation.socket.SimulationInSocket
import com.calmperson.cellularengine.domain.simulation.socket.SimulationOutSocket
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.system.measureTimeMillis

public class GridRuleController(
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
        private val TAG = GridRuleController::class.simpleName
    }

    private val rule = GameOfLife().apply { setBuffer(tripleBuffer.back) }
    private val ruleExecutor = GridRuleExecutor()
    private val candidateSelector = GridCandidateSelector(
        rule.neighborhood, chunkSize,
        tripleBuffer.getActiveBuffer().totalWidth,
        tripleBuffer.getActiveBuffer().totalHeight
    )

    public override fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {

            while (_isRunning.get()) {
                tripleBuffer.back.clear(true)

                val currGen = tripleBuffer.getCurrentReadBuffer()
                val duration = measureTimeMillis {
                    ruleExecutor.execute(rule, currGen, candidateSelector)
                }
                Gdx.app.log(TAG, "Gen step took $duration ms.")

                tripleBuffer.update()
                delay(delayDuration)
            }
        }
    }


    public override fun clear() {
        _isRunning.set(false)
        job?.cancel()
    }
}