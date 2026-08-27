package com.calmperson.cellular_field_fragment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.settings.settings_store.api.SettingsStoreRepository
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.data.SimulationRepository
import com.calmperson.simulation.api.statistics.SimulationStatistics
import com.calmperson.simulation.api.statistics.SimulationStatisticsManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
    private val simulationStatisticsManager: SimulationStatisticsManager,
    private val simulationRepository: SimulationRepository,
    private val ruleManager: RuleRepository,
    private val settingStoreRepository: SettingsStoreRepository
) : ViewModel() {

    companion object {
        private val TAG = CellularFieldFragmentViewModel::class.simpleName
    }

    val isDebugInfoEnabled: StateFlow<Boolean> =
        settingStoreRepository.isDebugInfoEnabled().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )

    val isGridEnabled: StateFlow<Boolean> = settingStoreRepository.isGridEnabled().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = false
    )

    val isSimulationFramesEnabled: StateFlow<Boolean> =
        settingStoreRepository.isSimulationFramesEnabled().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = false
        )

    val simulationList: Flow<List<Simulation>> = simulationRepository.getAll()

    private val _selectedSimulation: MutableStateFlow<Simulation?> = MutableStateFlow(null)
    val selectedSimulation: StateFlow<Simulation?>
        get() = _selectedSimulation

    @OptIn(ExperimentalUuidApi::class)
    val selectedSimulationRule: StateFlow<Rule?> = _selectedSimulation.filterNotNull()
        .map {
            withContext(Dispatchers.IO) {
                ruleManager.get(it.ruleId)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = null
        )

    fun selectSimulation(id: Long?) {

        if (id == null) {
            _selectedSimulation.value = null
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val simulation = simulationRepository.get(id)
            _selectedSimulation.value = simulation
        }
    }

    fun getStatistics(id: Long): Flow<SimulationStatistics?> = simulationStatisticsManager.getAsFlow(id)

    @OptIn(ExperimentalUuidApi::class)
    suspend fun getRuleName(ruleId: Uuid): String? = withContext(Dispatchers.IO) {
        ruleManager.get(ruleId)?.name
    }

    suspend fun deleteSimulation(id: Long) {
        withContext(Dispatchers.IO) {
            simulationRepository.remove(id)
        }
    }

}