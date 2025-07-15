package com.calmperson.cellularfieldfragment

import com.badlogic.gdx.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellularengine.contoller.CellularEngineController
import com.calmperson.cellularengine.data.spatialgrid.SpatialGridDoubleBuffer
import com.calmperson.cellularengine.data.celldataholder.CellData
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder
import com.calmperson.cellularengine.data.celldataholder.CellDataHolderDoubleBuffer
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
) : ViewModel() {

    private val spatialGridDoubleBuffer = SpatialGridDoubleBuffer()
    private val cellDataHolderDoubleBuffer = CellDataHolderDoubleBuffer()
    val cellularEngineController = CellularEngineController(
        spatialGridDoubleBuffer = spatialGridDoubleBuffer,
        cellDataHolderDoubleBuffer = cellDataHolderDoubleBuffer,
        coroutineScope = viewModelScope
    )


    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0

    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(false)

    init {
        // Temporary solution
        viewModelScope.launch(Dispatchers.Default) {
            cellularEngineController.addCells(
                start = -200, top = -200, end = 200, bottom = 200,
                cellData = CellData(Color.GRAY, 0, 0, 0, 0)
            )
        }
    }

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
        cellularEngineController.addCells(start, top, end, bottom, CellData(Color.BLUE, 0, 0, 0, 0))
    }

    fun removeCells(start: Int, top: Int, end: Int, bottom: Int) {
        cellularEngineController.removeCells(start, top, end, bottom)
    }

    fun getSpatialGridProvider(): DoubleBufferValueProvider<SpatialGrid> {
        return spatialGridDoubleBuffer
    }

    fun getCellDataHolderProvider(): DoubleBufferValueProvider<CellDataHolder> {
        return cellDataHolderDoubleBuffer
    }

    override fun onCleared() {
        cellularEngineController.stop()
        super.onCleared()
    }

}