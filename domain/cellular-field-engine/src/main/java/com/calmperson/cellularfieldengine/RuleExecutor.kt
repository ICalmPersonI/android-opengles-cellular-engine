package com.calmperson.cellularfieldengine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

abstract class RuleExecutor {

    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Default)
    private var job: Job? = null

    private var _isRunning = false

    val isRunning: Boolean
        get() = _isRunning


    fun start() {
        if (_isRunning) return
        _isRunning = true
        job = scope.launch {
            while (isRunning) {
                step()
            }
        }
    }

    fun stop() {
        _isRunning = false
        job?.cancel()
    }

    protected abstract fun step()

}