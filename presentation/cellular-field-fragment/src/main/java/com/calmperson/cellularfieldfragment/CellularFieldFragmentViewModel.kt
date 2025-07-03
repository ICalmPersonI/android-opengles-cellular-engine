package com.calmperson.cellularfieldfragment

import com.badlogic.gdx.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellularfield.doublebuffer.DoubleBuffer
import com.calmperson.cellularfield.doublebuffer.DoubleBufferUpdateController
import com.calmperson.cellularfield.rule.GameOfLife
import com.calmperson.cellularfield.field.CellData
import com.calmperson.cellularfield.field.CellDataHolderDoubleBuffer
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

    val spatialGridBuffer = DoubleBuffer(CHUNK_SIZE)
    val cellDataHolderBuffer = CellDataHolderDoubleBuffer()
    val updateController = DoubleBufferUpdateController(spatialGridBuffer)
    val rule = GameOfLife(updateController, viewModelScope, cellDataHolderBuffer)


    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0

    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(false)

    init {
        // Temporary solution
        viewModelScope.launch(Dispatchers.Default) {
            val coords = mutableListOf<Pair<Int, Int>>()
            for (x in -100 until 100) {
                for (y in -100 until 100) {
                    if (abs(x + y) % Random.Default.nextInt(1, 3) == 0) {
                        val cellData = CellData(Color.GRAY, 0)
                        cellDataHolderBuffer.currentGrid.put(x, y, cellData)
                        coords.add(Pair(x, y))
                    }
                }
            }
            updateController.addCells(coords, true)
        }
    }

    val isRunning: StateFlow<Boolean>
        get() = _isRunning

    fun start() {
        rule.start()
        _isRunning.value = rule.isRunning
    }

    fun stop() {
        rule.stop()
        _isRunning.value = rule.isRunning
    }

    fun setUpdateRate(updateRate: Int) {
        rule.scaleDelay(updateRate)
    }

    fun addCells(cellData: List<Pair<Int, Int>>) {
        cellData.forEach { (x, y) ->
            cellDataHolderBuffer.currentGrid.put(x, y, CellData(color = Color.WHITE, generation = 0))
        }
        updateController.addCells(cellData, !rule.isRunning)
    }

    override fun onCleared() {
        super.onCleared()
        rule.stop()
    }

}