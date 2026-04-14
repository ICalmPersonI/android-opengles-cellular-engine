package com.calmperson.cellular_field_fragment

import android.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.rule.RuleBuilder
import com.calmperson.rule.api.RuleManager
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.SimulationManager
import com.calmperson.spatial_grid.api.InitialContent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
    val simulationManager: SimulationManager,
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
                rule = RuleBuilder.countNeighbors().plusSelf().isIn(
                    array = byteArrayOf(0, 1, 2, 3, 5),
                    thenBranch = RuleBuilder.withSelf().shl(1).or(0),
                    elseBranch = RuleBuilder.countNeighbors().plusSelf().isIn(
                        array = byteArrayOf(4, 6, 7, 8, 9),
                        thenBranch = RuleBuilder.withSelf().shl(1).or(1),
                        elseBranch = RuleBuilder.returns(1)
                    )
                ).build(name = "Vote"),
                initialContent = InitialContent.RANDOM,
                initPosition = Pair(0, 0)
            )
        }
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

}