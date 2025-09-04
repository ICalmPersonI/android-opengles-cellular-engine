package com.calmperson.cellularfieldfragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellularengine.ErrorBroadcast
import com.calmperson.cellularengine.StatsTracker
import com.calmperson.cellularengine.data.repository.SimulationRepositoryImpl
import com.calmperson.cellularengine.domain.simulation.SimulationManager
import com.calmperson.cellularengine.domain.simulation.bounds.SimulationBoundsTripleBuffer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
) : ViewModel() {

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
        //createWindow(1500, 1500, 1000, 1000)
        //createWindow(1500, 1500, 1000, 1000)
        //createWindow(1500, 1500, 1000, 1000)
        createWindow(1500, 1500, 1128, 1128)
        createWindow(-4500, -4500, 7000, 7000)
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