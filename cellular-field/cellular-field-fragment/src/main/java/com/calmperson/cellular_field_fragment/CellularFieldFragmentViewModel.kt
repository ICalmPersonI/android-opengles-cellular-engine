package com.calmperson.cellular_field_fragment

import android.graphics.Color
import androidx.lifecycle.ViewModel
import com.calmperson.rule.Rule
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.SimulationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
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

    val simulationList: Flow<List<Simulation>> = simulationManager.getAll()

    val drawModeCellBrushSize: MutableStateFlow<Float> = MutableStateFlow(1f)
    val drawModeCellStatePickerValue: MutableStateFlow<Pair<Int, Int>> = MutableStateFlow(Pair(5, Color.RED))

    val cellularFieldFrequencyScale: MutableStateFlow<Float> = MutableStateFlow(1f)

    private val _isDrawModeEnabled: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isDrawModeEnabled: StateFlow<Boolean>
        get() = _isDrawModeEnabled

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
        _isDrawModeEnabled.value = true
    }

    fun disableDrawMode() {
        _isDrawModeEnabled.value = false
    }

    suspend fun getSimulation(id: Long): Simulation? {
        return simulationManager.get(id)
    }

    suspend fun createSimulation(name: String, width: Int, height: Int, rule: Rule): Long {
        return simulationManager.create(name, width, height, rule)
    }

}