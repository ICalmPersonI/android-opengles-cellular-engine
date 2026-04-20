package com.calmperson.cellular_field_fragment.reset_simulation_dialog_fragment

import androidx.lifecycle.ViewModel
import com.calmperson.simulation.api.SimulationManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ResetSimulationDialogFragmentViewModel @Inject constructor(
    private val simulationManager: SimulationManager
) : ViewModel() {

}