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

abstract class Rule(
    private val updateController: UpdateController,
    private val coroutineScope: CoroutineScope
) : CoordinateAdapter() {

    companion object {
        const val DEAD_CELL_VALUE = Long.MAX_VALUE
        private const val BASE_DELAY_DURATION = 10L
    }

    private var job: Job? = null

    private val _isRunning = AtomicBoolean()
    private var delayDuration = BASE_DELAY_DURATION

    val isRunning: Boolean
        get() = _isRunning.get()


    fun start() {
        if (_isRunning.get()) return
        _isRunning.set(true)
        job = coroutineScope.launch(Dispatchers.Default) {
            while (_isRunning.get()) {
                step(updateController.getCells())
                delay(delayDuration)
            }
        }
    }

    fun stop() {
        _isRunning.set(false)
        job?.cancel()
    }

    fun scaleDelay(factor: Int) {
        delayDuration = BASE_DELAY_DURATION * factor
    }

    fun update(nextGen: LongArray) {
        updateController.update(nextGen)
    }

    protected abstract fun step(cells: Long2BooleanMap)

}