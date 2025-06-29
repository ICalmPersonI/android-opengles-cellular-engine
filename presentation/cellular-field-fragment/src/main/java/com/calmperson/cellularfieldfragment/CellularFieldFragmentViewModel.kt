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
        const val CHUNK_SIZE = 64
    }

    val controller: SpatialGridController = SpatialGridController(CHUNK_SIZE)
    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0

    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(false)

    init {
        // Temporary solution
        viewModelScope.launch(Dispatchers.Default) {
            val nextGen = mutableListOf<Cell>()
            for (i in -100 until 100) {
                for (j in -100 until 100) {
                    if (abs(i + j) % Random.Default.nextInt(1, 3) == 0) {
                        nextGen.add(Cell(i, j, Color.GRAY))
                    }
                }
            }

            controller.update(nextGen.toTypedArray())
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

    fun addCells(cells: Array<Cell>) {
        controller.addCells(cells)
        controller.update(emptyArray())
    }

    override fun onCleared() {
        super.onCleared()
        //controller.clear()
    }

}