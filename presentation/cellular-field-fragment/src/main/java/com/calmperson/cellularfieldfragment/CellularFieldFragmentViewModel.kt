package com.calmperson.cellularfieldfragment

import com.badlogic.gdx.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellularfield.spatialgrid.Cell
import com.calmperson.cellularfield.rule.GameOfLife
import com.calmperson.cellularfield.rule.Rule
import com.calmperson.cellularfield.spatialgrid.SpatialGridController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs
import kotlin.random.Random

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
) : ViewModel() {

    companion object {
        const val CHUNK_SIZE = 32
    }

    val controller: SpatialGridController = SpatialGridController(CHUNK_SIZE)
    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0

    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(false)

    init {
        // Temporary solution
        viewModelScope.launch(Dispatchers.Default) {
            val cells = mutableListOf<Cell>()
            for (x in -500 until 500) {
                for (y in -500 until 500) {
                    if (abs(x + y) % Random.Default.nextInt(1, 3) == 0) {
                        cells.add(Cell(x, y, Color.GRAY))
                    }
                }
            }
            controller.addCells(cells.toTypedArray())
        }
    }

    val isRunning: StateFlow<Boolean>
        get() = _isRunning

    fun start() {
        controller.start()
        _isRunning.value = controller.rule.isRunning
    }

    fun stop() {
        controller.stop()
        _isRunning.value = controller.rule.isRunning
    }

    fun setUpdateRate(updateRate: Int) {
        controller.scaleDelay(updateRate)
    }

    fun addCells(cells: List<Cell>) {
        controller.addCells(cells.toTypedArray())
    }

    override fun onCleared() {
        super.onCleared()
        //controller.clear()
    }

}