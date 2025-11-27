package com.calmperson.cellularfieldfragment

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.android_native_ops.SpatialGridProcessorJNI
import com.calmperson.android_native_ops.SpatialGridUtilsJNI
import com.calmperson.core.data.repository.SimulationRepositoryImpl
import com.calmperson.core.rule.GameOfLife
import com.calmperson.core.rule.VoteDNA
import com.calmperson.core.scene.aabbtree.AABBTreeTripleBuffer
import com.calmperson.core.scene.simulation.bounds.SimulationBoundsManager
import com.calmperson.core.simulation.SimulationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
) : ViewModel() {

    companion object {
        private val TAG = CellularFieldFragmentViewModel::class.simpleName
    }

    val simulationRepository = SimulationRepositoryImpl()
    val simulationBoundsAABBTreeTripleBuffer = AABBTreeTripleBuffer()
    val simulationBoundsManager = SimulationBoundsManager(simulationBoundsAABBTreeTripleBuffer)
    val simulationManager = SimulationManager(
        simulationRepository = simulationRepository,
        spatialGridProcessorFactory = { SpatialGridProcessorJNI() },
        spatialGridUtils = SpatialGridUtilsJNI(),
        simulationBoundsManager = simulationBoundsManager,
        simulationBoundsAABBTreeTripleBuffer = simulationBoundsAABBTreeTripleBuffer
    )

    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0
    var selectedSimulationId: Short = -1

    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val isRunning: StateFlow<Boolean>
        get() = _isRunning

    init {
        createWindow(0, 0, 2000, 2000)
        simulationRepository.get(0)!!.collectStatistics { genNumber, currGenDur, avgGenDur, stateCount ->
            Log.i(
                TAG,
                "Gen number: ${genNumber}, " +
                        "Curr gen duration: $currGenDur ms, " +
                        "Avg gen duration: $avgGenDur ms, " +
                        "Dead cells: ${stateCount.count { (it and 1) == 0 }}"
            )
        }

        /*
        createWindow(0, 0, 128, 128)
        createWindow(200, 200, 128, 128)
        createWindow(-200, -200, 128, 128)
        createWindow(200, -200, 128 * 2, 128 * 2)
        createWindow(400, 400, 128, 128)
        createWindow(1, 0, 128, 128)
        createWindow(1500, 1500, 1000, 1000)
        createWindow(1500, 1500, 1000, 1000)
        createWindow(1500, 1500, 1128, 1128)
        createWindow(1500, 1500, 128 * 2, 128 * 2)
        createWindow(-1500, 1500, 700, 700)
        createWindow(-1128, 1128, 1128, 1128)
        createWindow(5, 0, 1128, 1128)
        createWindow(-1128, 0, 1128, 1128)
        createWindow(1, 1, 128 * 2, 128 * 2)
        createWindow(0, 0, 128, 128)


        simulationManager.connect(0, SimulationSocketSide.BOTTOM, 9, SimulationSocketSide.RIGHT)
        simulationManager.connect(0, SimulationSocketSide.LEFT, 5, SimulationSocketSide.TOP)
         */
    }

    fun createWindow(x: Int, y: Int, width: Int, height: Int) {
        simulationManager.create(x, y, width, height, VoteDNA(), viewModelScope)
    }

    fun putCells(centerX: Int, centerY: Int, cellState: Byte) {
        val simulationBounds = simulationBoundsManager.get(centerX, centerY)
        if (simulationBounds == null) {
            Log.e(TAG, "No simulation found at x=$centerX, y=$centerY.")
            return
        }

        val simulationId = simulationBounds.id.toShort()
        val result =
            simulationManager.putCells(simulationId, centerX, centerY, cellState, cellBrushSize)
        if (!result) {
            Log.e(
                TAG,
                "A simulation with id=${simulationBounds.id} is currently running; stop it before adding cells."
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
    }

}