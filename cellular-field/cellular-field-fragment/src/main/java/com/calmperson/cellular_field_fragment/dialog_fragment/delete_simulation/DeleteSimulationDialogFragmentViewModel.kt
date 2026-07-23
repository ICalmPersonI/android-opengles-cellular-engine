package com.calmperson.cellular_field_fragment.dialog_fragment.delete_simulation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.calmperson.simulation.api.data.SimulationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DeleteSimulationDialogFragmentViewModel @Inject constructor(
    private val simulationRepository: SimulationRepository
) : ViewModel() {

    fun deleteSimulation(id: Long) = viewModelScope.launch(Dispatchers.IO) {
        simulationRepository.remove(id)
    }

}