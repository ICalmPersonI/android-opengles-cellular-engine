package com.calmperson.presentation.cellularfield

import androidx.lifecycle.ViewModel
import com.calmperson.cellularfieldengine.CellRepository
import com.calmperson.cellularfieldengine.GameOfLife
import com.calmperson.cellularfieldengine.RuleExecutor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor() : ViewModel() {

    companion object {
        const val CHUNK_SIZE = 64
    }

    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0
    var updateRate: Int = 0

    val repository = CellRepository(CHUNK_SIZE)
    private val _currentRule: MutableStateFlow<RuleExecutor> = MutableStateFlow(GameOfLife(repository))
    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(currentRule.value.isRunning)

    val currentRule: StateFlow<RuleExecutor>
        get() = _currentRule
    val isRunning: StateFlow<Boolean>
        get() = _isRunning

    fun start() {
        currentRule.value.start()
        _isRunning.value = currentRule.value.isRunning
    }

    fun stop() {
        currentRule.value.stop()
        _isRunning.value = currentRule.value.isRunning
    }

}