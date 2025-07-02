package com.calmperson.cellularfield.rule

import com.calmperson.cellularfield.doublebuffer.DoubleBufferUpdateController
import com.calmperson.cellularfield.spatialgrid.SpatialGrid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

abstract class Rule(
    private val updateController: DoubleBufferUpdateController,
    private val coroutineScope: CoroutineScope
) {

    companion object {
        private const val BASE_DELAY_DURATION = 10L
    }

    private var job: Job? = null

    private var _isRunning = false
    private var delayDuration = 10L

    val isRunning: Boolean
        get() = _isRunning


    fun start() {
        if (_isRunning) return
        _isRunning = true
        job = coroutineScope.launch(Dispatchers.Default) {
            while (_isRunning) {
                step(updateController.buffer.currentGrid)
                delay(delayDuration)
            }
        }
    }

    fun stop() {
        _isRunning = false
        job?.cancel()
    }

    fun scaleDelay(factor: Int) {
        delayDuration = BASE_DELAY_DURATION * factor
    }

    fun update(cells: LongArray) {
        updateController.update(cells)
    }

    protected abstract fun step(grid: SpatialGrid)

}