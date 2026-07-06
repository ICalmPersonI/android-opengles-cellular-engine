package com.calmperson.cellular_field_fragment

import android.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.rule_registry.rule_manager.api.RuleManager
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.SimulationManager
import com.calmperson.spatial_grid.api.SpatialGridContent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
    private val simulationManager: SimulationManager,
    private val ruleManager: RuleManager,
) : ViewModel() {

    companion object {
        private val TAG = CellularFieldFragmentViewModel::class.simpleName
    }

    init {
        viewModelScope.launch {
            simulationManager.create(
                name = "Simulation №1",
                width = 2046, height = 2046,
                ruleId = ruleManager.findByName("Vote")!!.id,
                spatialGridContent = SpatialGridContent.RANDOM,
                initPosition = Pair(0, 0)
            )

            simulationManager.create(
                name = "Simulation №2",
                width = 2046, height = 2046,
                ruleId = ruleManager.findByName("Vote")!!.id,
                spatialGridContent = SpatialGridContent.RANDOM,
                initPosition = Pair(0, 0)
            )
        }
    }


    val isSimulationFramesEnabled: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val isGridEnabled: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isDebugInformationEnabled: MutableStateFlow<Boolean> = MutableStateFlow(true)

    val simulationList: Flow<List<Simulation>> = simulationManager.getAll()

    val drawModeCellBrushSize: MutableStateFlow<Float> = MutableStateFlow(1f)
    val drawModeCellStatePickerValue: MutableStateFlow<Pair<Int, Int>> = MutableStateFlow(Pair(5, Color.RED))

    val cellularFieldFrequencyScaleFactor: MutableStateFlow<Float> = MutableStateFlow(1f)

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

    fun getRuleName(ruleId: UUID): String? {
        return ruleManager.get(ruleId)?.name
    }

}