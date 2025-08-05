package com.calmperson.cellularengine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

public object StatsTracker {

    private const val UPDATE_DELAY_MILLISECONDS = 1000L

    private val scope = CoroutineScope(Dispatchers.Main)

    private val _broadcaster: MutableSharedFlow<IntArray> = MutableSharedFlow()
    public val broadcaster: SharedFlow<IntArray>
        get() = _broadcaster

    private var lastUpdateTime: Long = 0L

    internal fun emit(value: IntArray) {
        if (System.currentTimeMillis() - lastUpdateTime < UPDATE_DELAY_MILLISECONDS) return
        scope.launch {
            _broadcaster.emit(value)
        }
    }

    internal fun clear() {
        scope.cancel()
    }

}