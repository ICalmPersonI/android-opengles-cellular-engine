package com.calmperson.cellularengine.rule

import com.calmperson.cellularengine.adapter.CoordinateAdapter
import com.calmperson.cellularengine.contoller.UpdateController
import it.unimi.dsi.fastutil.longs.Long2BooleanMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

public abstract class Rule(
    private val updateController: UpdateController,
    private val coroutineScope: CoroutineScope
) : CoordinateAdapter() {

    public companion object {
        public const val DEAD_CELL_VALUE: Long = Long.MAX_VALUE
        private const val BASE_DELAY_DURATION = 10L
    }

    private var job: Job? = null

    private val _isRunning = AtomicBoolean()
    private var delayDuration = BASE_DELAY_DURATION

    public val isRunning: Boolean
        get() = _isRunning.get()


    public fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {
            while (_isRunning.get()) {
                step(updateController.getCells())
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

    public fun update(nextGen: LongArray) {
        updateController.update(nextGen)
    }

    protected abstract fun step(cells: Long2BooleanMap)

}