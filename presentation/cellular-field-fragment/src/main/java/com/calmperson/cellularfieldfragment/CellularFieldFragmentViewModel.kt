package com.calmperson.cellularfieldfragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.contoller.CellularEngineController
import com.calmperson.cellularengine.data.spatialgrid.SpatialGridDoubleBuffer
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
) : ViewModel() {

    private val spatialGridDoubleBuffer = SpatialGridDoubleBuffer()
    val cellularEngineController = CellularEngineController(
        spatialGridDoubleBuffer = spatialGridDoubleBuffer,
        coroutineScope = viewModelScope
    )


    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0

    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val isRunning: StateFlow<Boolean>
        get() = _isRunning

    fun start() {
        cellularEngineController.start()
        _isRunning.value = cellularEngineController.isRunning()
    }

    fun stop() {
        cellularEngineController.stop()
        _isRunning.value = cellularEngineController.isRunning()
    }

    fun scaleUpdateRate(scaleFactor: Int) {
        cellularEngineController.scaleUpdateRate(scaleFactor)
    }

    fun addCells(start: Int, top: Int, end: Int, bottom: Int) {
        cellularEngineController.addCells(start, top, end, bottom, Constants.DEFAULT_CELL_STATE)
    }

    fun removeCells(start: Int, top: Int, end: Int, bottom: Int) {
        cellularEngineController.removeCells(start, top, end, bottom)
    }

    fun getSpatialGridProvider(): DoubleBufferValueProvider<SpatialGrid> {
        return spatialGridDoubleBuffer
    }

    override fun onCleared() {
        cellularEngineController.clear()
        super.onCleared()
    }

}