package com.calmperson.cellularfieldfragment

import com.badlogic.gdx.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellularfield.spatialgrid.Cell
import com.calmperson.cellularfield.rule.GameOfLife
import com.calmperson.cellularfield.rule.Rule
import com.calmperson.cellularfield.spatialgrid.DoubleBuffer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs
import kotlin.random.Random

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor() : ViewModel() {

    companion object {
        const val CHUNK_SIZE = 64
    }

    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0

    val buffer = DoubleBuffer(CHUNK_SIZE)
    private val _currentRule: MutableStateFlow<Rule> = MutableStateFlow(GameOfLife(buffer))
    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(currentRule.value.isRunning)

    init {
        // Temporary solution
        viewModelScope.launch(Dispatchers.Default) {
            buffer.update { nextGen ->
                for (i in -100 until 100) {
                    for (j in -100 until 100) {
                        if (abs(i + j) % Random.Default.nextInt(1, 3) == 0) {
                            nextGen.put(i, j, Cell(i, j, Color.CYAN))
                        }
                    }
                }
            }
        }
    }

    val currentRule: StateFlow<Rule>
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

    fun setUpdateRate(updateRate: Int) {
        _currentRule.value.scaleDelay(updateRate)
    }

}