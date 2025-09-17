package com.calmperson.cellularengine.domain.engine

import com.calmperson.cellularengine.domain.simulation.socket.SimulationInSocket
import com.calmperson.cellularengine.domain.simulation.socket.SimulationOutSocket
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.Job
import java.util.concurrent.atomic.AtomicBoolean

public abstract class RuleController(
    protected val tripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, MutableSpatialGrid>,
    protected val leftOutSocket: SimulationOutSocket,
    protected val topOutSocket: SimulationOutSocket,
    protected val rightOutSocket: SimulationOutSocket,
    protected val bottomOutSocket: SimulationOutSocket,
    protected val leftInSocket: SimulationInSocket,
    protected val topInSocket: SimulationInSocket,
    protected val rightInSocket: SimulationInSocket,
    protected val bottomInSocket: SimulationInSocket,
) {

    public companion object {
        protected val TAG: String? = RuleController::class.simpleName
        protected const val BASE_DELAY_DURATION: Long = 10L
    }

    protected val threadCount: Int = Runtime.getRuntime().availableProcessors().coerceAtLeast(2)

    protected var job: Job? = null
    protected var delayDuration: Long = BASE_DELAY_DURATION

    protected val _isRunning: AtomicBoolean = AtomicBoolean()
    public val isRunning: Boolean
        get() = _isRunning.get()
    
    public abstract fun start()

    public fun stop() {
        _isRunning.set(false)
        job?.cancel()
    }

    public fun scaleDelay(factor: Int) {
        delayDuration = BASE_DELAY_DURATION * factor
    }
    
    public abstract fun clear()

}