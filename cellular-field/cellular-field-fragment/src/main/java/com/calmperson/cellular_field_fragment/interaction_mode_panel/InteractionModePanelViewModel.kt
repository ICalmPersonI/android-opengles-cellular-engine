package com.calmperson.cellular_field_fragment.interaction_mode_panel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InteractionModePanelViewModel : ViewModel() {

    companion object {
        const val SIMULATION_FREQ_SLIDER_VALUE_FROM = 0f
        const val SIMULATION_FREQ_SLIDER_VALUE_TO = 10f
        const val SIMULATION_FREQ_SLIDER_VALUE_STEP_SIZE = 1f
    }

    private val _simulationFrequency: MutableStateFlow<Float> = MutableStateFlow(1f)
    val simulationFrequency: StateFlow<Float>
        get() = _simulationFrequency.asStateFlow()

    fun setSimulationFrequency(value: Float) {
        _simulationFrequency.value = value
    }

}