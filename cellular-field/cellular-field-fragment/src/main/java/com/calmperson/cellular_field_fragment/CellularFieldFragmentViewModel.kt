package com.calmperson.cellular_field_fragment

import androidx.lifecycle.ViewModel
import com.calmperson.rule.Rule
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.SimulationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
    val simulationManager: SimulationManager
) : ViewModel() {

    companion object {
        private val TAG = CellularFieldFragmentViewModel::class.simpleName
    }


    val cellBrushSize: MutableStateFlow<Int> = MutableStateFlow(1)
    var cellBrushStateId: MutableStateFlow<Int> = MutableStateFlow(1)
    val simulationFrequencyScale: MutableStateFlow<Int> = MutableStateFlow(1)

    private val _selectedSimulationDrawMode: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val selectedSimulationDrawMode: StateFlow<Boolean>
        get() = _selectedSimulationDrawMode

    private val _selectedSimulation: MutableStateFlow<Simulation?> = MutableStateFlow(null)
    val selectedSimulation: StateFlow<Simulation?>
        get() = _selectedSimulation

    suspend fun selectSimulation(id: Long?) {
        if (id == null) {
            _selectedSimulation.value = null
            return
        }
        val simulation = simulationManager.get(id)
        _selectedSimulation.value = simulation
    }

    fun enableDrawMode() {
        _selectedSimulationDrawMode.value = true
    }

    fun disableDrawMode() {
        _selectedSimulationDrawMode.value = false
    }

    suspend fun getSimulation(id: Long): Simulation? {
        return simulationManager.get(id)
    }

    suspend fun createSimulation(rule: Rule): Long {
        return simulationManager.create(rule = rule)
    }

}