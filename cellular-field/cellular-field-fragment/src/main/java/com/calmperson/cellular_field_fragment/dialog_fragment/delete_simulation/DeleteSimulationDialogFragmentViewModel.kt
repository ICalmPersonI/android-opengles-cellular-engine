package com.calmperson.cellular_field_fragment.dialog_fragment.delete_simulation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.simulation.api.SimulationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeleteSimulationDialogFragmentViewModel @Inject constructor(
    private val simulationManager: SimulationManager
) : ViewModel() {

    fun deleteSimulation(id: Long) = viewModelScope.launch {
        simulationManager.remove(id)
    }

}