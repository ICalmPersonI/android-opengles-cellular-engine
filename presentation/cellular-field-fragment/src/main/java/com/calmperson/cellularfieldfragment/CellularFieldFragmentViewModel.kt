package com.calmperson.cellularfieldfragment

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellularengine.ErrorBroadcast
import com.calmperson.cellularengine.StatsTracker
import com.calmperson.cellularengine.data.repository.SimulationRepositoryImpl
import com.calmperson.cellularengine.domain.simulation.SimulationManager
import com.calmperson.cellularengine.domain.simulation.bounds.SimulationBoundsTripleBuffer
import com.calmperson.cellularengine.domain.simulation.socket.SimulationSocketSide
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
    val simulationTreeTripleBuffer = SimulationBoundsTripleBuffer()
    val simulationManager = SimulationManager(simulationRepository, simulationTreeTripleBuffer)

    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0
    var selectedSimulationId: Short = -1

    private val _isRunning: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val isRunning: StateFlow<Boolean>
        get() = _isRunning

    init {
        createWindow(0, 0, 128, 128)
        createWindow(200, 200, 128, 128)
        createWindow(-200, -200, 128, 128)
        createWindow(200, -200, 128 * 2, 128 * 2)
        createWindow(400, 400, 128, 128)
        //createWindow(1, 0, 128, 128)
        //createWindow(1500, 1500, 1000, 1000)
        //createWindow(1500, 1500, 1000, 1000)
        //createWindow(1500, 1500, 1000, 1000)
        createWindow(1500, 1500, 1128, 1128)
        createWindow(1500, 1500, 128 * 2, 128 * 2)
        createWindow(-1500, 1500, 700, 700)
        //createWindow(-4500, -4500, 7000, 7000)
        //simulationTreeTripleBuffer.back.printTree()

        val result = simulationManager.connect(0, SimulationSocketSide.LEFT, 5, SimulationSocketSide.TOP)
        Log.i(TAG, "0 to 5 have been connected $result")
    }

    fun createWindow(x: Int, y: Int, width: Int, height: Int) {
        simulationManager.create(x, y, width, height, viewModelScope)
    }

    override fun onCleared() {
        StatsTracker.clear()
        ErrorBroadcast.clear()
        super.onCleared()
    }

}