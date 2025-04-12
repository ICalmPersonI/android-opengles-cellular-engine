package com.calmperson.cellularautomaton.view.fragment.cellularfield

import androidx.lifecycle.ViewModel
import com.calmperson.cellularfieldengine.CellRepository
import com.calmperson.cellularfieldengine.GameOfLife
import com.calmperson.cellularfieldengine.RuleExecutor
import kotlinx.coroutines.flow.MutableStateFlow

class CellularFieldFragmentViewModel(
) : ViewModel() {

    companion object {
        const val CHUNK_SIZE = 64
    }

    var fieldMode: FiledMode = FiledMode.MOVE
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