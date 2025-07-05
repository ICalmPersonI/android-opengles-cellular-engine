package com.calmperson.cellularengine.rule

import com.calmperson.cellularengine.contoller.UpdateController
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

abstract class Rule(
    private val updateController: UpdateController,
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
                step(updateController.getCells())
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

    fun update(hashes: LongArray) {
        updateController.update(hashes)
    }

    protected abstract fun step(cells: Long2BooleanOpenHashMap)

}