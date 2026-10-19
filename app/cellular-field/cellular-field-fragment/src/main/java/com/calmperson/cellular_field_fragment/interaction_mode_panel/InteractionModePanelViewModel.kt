package com.calmperson.cellular_field_fragment.interaction_mode_panel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class InteractionModePanelViewModel : ViewModel() {

    companion object {
        const val SIMULATION_DELAY_SLIDER_DEFAULT_VALUE = 10L
        const val SIMULATION_DELAY_SLIDER_VALUE_FROM = 0L
        const val SIMULATION_DELAY_SLIDER_VALUE_TO = 100L
        const val SIMULATION_DELAY_SLIDER_VALUE_STEP_SIZE = 10L
    }

    private val _simulationDelay: MutableStateFlow<Long> = MutableStateFlow(SIMULATION_DELAY_SLIDER_DEFAULT_VALUE)
    val simulationDelay: StateFlow<Long>
        get() = _simulationDelay.asStateFlow()

    fun setSimulationDelay(value: Long) {
        _simulationDelay.value = value
    }

}