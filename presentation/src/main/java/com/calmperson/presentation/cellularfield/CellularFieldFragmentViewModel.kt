package com.calmperson.presentation.cellularfield

import androidx.lifecycle.ViewModel
import com.calmperson.cellularfieldengine.CellRepository
import com.calmperson.cellularfieldengine.GameOfLife
import com.calmperson.cellularfieldengine.RuleExecutor
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor() : ViewModel() {

    companion object {
        const val CHUNK_SIZE = 64
    }

    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0

    val repository = CellRepository(CHUNK_SIZE)
    private val currentRule: MutableStateFlow<RuleExecutor> = MutableStateFlow(GameOfLife(repository))

    fun start() {
        currentRule.value.start()
    }

    fun stop() {
        currentRule.value.stop()
    }

    fun isRunning() = currentRule.value.isRunning

}