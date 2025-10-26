package com.calmperson.cellularengine.domain.simulation


import com.badlogic.gdx.Gdx
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer
import com.calmperson.cellularengine.domain.spatialgrid.processor.SpatialGridCoreProcessor
import com.calmperson.cellularengine.domain.spatialgrid.processor.SpatialGridEdgeProcessor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.system.measureTimeMillis

public class SimulationController(
    private val coroutineScope: CoroutineScope,
    private val tripleBuffer: SpatialGridTripleBuffer,
    private val spatialGridCoreProcessor: SpatialGridCoreProcessor,
    private val spatialGridEdgeProcessor: SpatialGridEdgeProcessor
) {

    public companion object {
        private val TAG: String? = SimulationController::class.simpleName
        private const val BASE_DELAY_DURATION: Long = 10L
    }

    private var job: Job? = null
    private var delayDuration: Long = BASE_DELAY_DURATION

    private val _isRunning: AtomicBoolean = AtomicBoolean()
    public val isRunning: Boolean
        get() = _isRunning.get()

    public fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {

            while (_isRunning.get()) {
                tripleBuffer.back.clear()

                val duration = measureTimeMillis {
                    spatialGridCoreProcessor.process(tripleBuffer)
                    spatialGridEdgeProcessor.process(tripleBuffer)
                }
                Gdx.app.log(TAG, "Gen step took $duration ms.")

                tripleBuffer.update()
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
    }

}
