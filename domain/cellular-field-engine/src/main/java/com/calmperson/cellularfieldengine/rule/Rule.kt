package com.calmperson.cellularfieldengine.rule

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

abstract class Rule {

    companion object {
        private const val BASE_DELAY_DURATION = 10L
    }

    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
    private var job: Job? = null

    private var _isRunning = false
    private var delayDuration = 10L

    val isRunning: Boolean
        get() = _isRunning


    fun start() {
        if (_isRunning) return
        _isRunning = true
        job = scope.launch {
            while (isRunning) {
                step()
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

    protected abstract fun step()

}