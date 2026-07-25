package com.calmperson.cellular_field_fragment

import android.graphics.Color
import androidx.lifecycle.ViewModel
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.data.SimulationRepository
import com.calmperson.simulation.api.statistics.SimulationStatistics
import com.calmperson.simulation.api.statistics.SimulationStatisticsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
    private val simulationStatisticsManager: SimulationStatisticsManager,
    private val simulationRepository: SimulationRepository,
    private val ruleManager: RuleRepository,
) : ViewModel() {

    companion object {
        private val TAG = CellularFieldFragmentViewModel::class.simpleName
    }

    val isSimulationFramesEnabled: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val isGridEnabled: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isDebugInformationEnabled: MutableStateFlow<Boolean> = MutableStateFlow(true)

    val simulationList: Flow<List<Simulation>> = simulationRepository.getAll()

    val drawModeCellBrushSize: MutableStateFlow<Float> = MutableStateFlow(1f)
    val drawModeCellStatePickerValue: MutableStateFlow<Pair<Int, Int>> = MutableStateFlow(Pair(5, Color.RED))

    val cellularFieldFrequencyScaleFactor: MutableStateFlow<Float> = MutableStateFlow(1f)

    private val _isDrawModeEnabled: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isDrawModeEnabled: StateFlow<Boolean>
        get() = _isDrawModeEnabled

    private val _selectedSimulation: MutableStateFlow<Simulation?> = MutableStateFlow(null)
    val selectedSimulation: StateFlow<Simulation?>
        get() = _selectedSimulation

    suspend fun selectSimulation(id: Long?) = withContext(Dispatchers.IO) {
        if (id == null) {
            _selectedSimulation.value = null
            return@withContext
        }
        val simulation = simulationRepository.get(id)
        _selectedSimulation.value = simulation
    }

    fun enableDrawMode() {
        _isDrawModeEnabled.value = true
    }

    fun disableDrawMode() {
        _isDrawModeEnabled.value = false
    }

    @OptIn(ExperimentalUuidApi::class)
    suspend fun getRuleName(ruleId: Uuid): String? = withContext(Dispatchers.IO) {
        ruleManager.get(ruleId)?.name
    }

    fun getStatistics(id: Long): Flow<SimulationStatistics?> = simulationStatisticsManager.getAsFlow(id)

    suspend fun deleteSimulation(id: Long) {
        withContext(Dispatchers.IO) {
            simulationRepository.remove(id)
        }
    }

}