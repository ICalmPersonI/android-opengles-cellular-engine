package com.calmperson.cellular_field_fragment

import androidx.lifecycle.ViewModel
import com.calmperson.rule.Rule
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.SimulationManager
import com.calmperson.spatial_grid.api.SpatialGridInstance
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
    val simulationFrequencyScale: MutableStateFlow<Int> = MutableStateFlow(1)

    private val _selectedCellStateId: MutableStateFlow<Int> = MutableStateFlow(1)
    val selectedCellStateId: StateFlow<Int>
        get() = _selectedCellStateId

    private val _isDrawModeEnabled: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isDrawModeEnabled: StateFlow<Boolean>
        get() = _isDrawModeEnabled

    private val _selectedSimulation: MutableStateFlow<Simulation?> = MutableStateFlow(null)
    val selectedSimulation: StateFlow<Simulation?>
        get() = _selectedSimulation

    private val _selectedSpatialGrid: MutableStateFlow<SpatialGridInstance?> = MutableStateFlow(null)
    val selectedSpatialGrid: StateFlow<SpatialGridInstance?>
        get() = _selectedSpatialGrid

    suspend fun selectSimulation(id: Long?) {
        if (id == null) {
            _selectedSimulation.value = null
            return
        }
        val simulation = simulationManager.get(id)
        _selectedSimulation.value = simulation
    }

    fun selectSpatialGrid(spatialGridInstance: SpatialGridInstance?) {
        _selectedSpatialGrid.value = spatialGridInstance
    }

    fun enableDrawMode() {
        _isDrawModeEnabled.value = true
    }

    fun disableDrawMode() {
        _isDrawModeEnabled.value = false
    }

    fun selectCellStateId(cellStateId: Int) {
        _selectedCellStateId.value = cellStateId
    }

    suspend fun getSimulation(id: Long): Simulation? {
        return simulationManager.get(id)
    }

    suspend fun createSimulation(rule: Rule): Long {
        return simulationManager.create(rule = rule)
    }

}