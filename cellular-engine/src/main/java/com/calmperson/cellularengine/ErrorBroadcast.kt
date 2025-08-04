package com.calmperson.cellularengine

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

public object ErrorBroadcast {

    private val scope = CoroutineScope(Dispatchers.Main)

    private val _broadcaster: MutableSharedFlow<String> = MutableSharedFlow()
    public val broadcaster: SharedFlow<String>
        get() = _broadcaster

    internal fun emit(value: String) {
        scope.launch {
            _broadcaster.emit(value)
        }
    }

    internal fun clear() {
        scope.cancel()
    }

}