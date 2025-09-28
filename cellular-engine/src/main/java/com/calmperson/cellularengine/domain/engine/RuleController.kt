package com.calmperson.cellularengine.domain.engine

import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer
import kotlinx.coroutines.Job
import java.util.concurrent.atomic.AtomicBoolean

public abstract class RuleController(
    protected val tripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, MutableSpatialGrid>,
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