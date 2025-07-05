package com.calmperson.cellularfieldfragment

import com.badlogic.gdx.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellularengine.contoller.CellularEngineController
import com.calmperson.cellularengine.spatialgrid.SpatialGridDoubleBuffer
import com.calmperson.cellularengine.celldataholder.CellData
import com.calmperson.cellularengine.celldataholder.CellDataHolder
import com.calmperson.cellularengine.celldataholder.CellDataHolderDoubleBuffer
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider
import com.calmperson.cellularengine.spatialgrid.SpatialGrid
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

    private val spatialGridDoubleBuffer = SpatialGridDoubleBuffer(CHUNK_SIZE)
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
            val cells = mutableListOf<Triple<Int, Int, CellData>>()
            for (x in -100 until 100) {
                for (y in -100 until 100) {
                    if (abs(x + y) % Random.Default.nextInt(1, 3) == 0) {
                        val cellData = CellData(Color.GRAY, 0)
                        cells.add(Triple(x, y, cellData))
                    }
                }
            }
            cellularEngineController.addCells(cells)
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

    fun addCells(cellData: List<Triple<Int, Int, CellData>>) {
        cellularEngineController.addCells(cellData)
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