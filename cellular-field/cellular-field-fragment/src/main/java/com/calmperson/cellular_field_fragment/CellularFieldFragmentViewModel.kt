package com.calmperson.cellular_field_fragment

import androidx.lifecycle.ViewModel
import com.calmperson.rule.Rule
import com.calmperson.simulation.api.Simulation
import com.calmperson.simulation.api.SimulationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CellularFieldFragmentViewModel @Inject constructor(
    private val simulationManager: SimulationManager
) : ViewModel() {

    companion object {
        private val TAG = CellularFieldFragmentViewModel::class.simpleName
    }

    var fieldMode: FieldMode = FieldMode.MOVE
    var cellBrushSize: Int = 0
    var cellBrushState: UByte = 1u
    var selectedSpatialGridId: Long? = null


    suspend fun getSimulation(id: Long): Simulation? {
        return simulationManager.get(id)
    }

    fun updateStatistic(id: Long, genDuration: Int) {
        simulationManager.updateStatistic(id, genDuration, null)
    }

    suspend fun createSimulation(rule: Rule): Long {
        return simulationManager.create(rule = rule)
    }

}