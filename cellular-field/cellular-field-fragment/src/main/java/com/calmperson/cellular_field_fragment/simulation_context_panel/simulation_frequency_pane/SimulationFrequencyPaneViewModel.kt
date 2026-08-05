package com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_frequency_pane

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SimulationFrequencyPaneViewModel : ViewModel() {

    private val _isPaneOpen: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isPaneOpen: StateFlow<Boolean>
        get() = _isPaneOpen.asStateFlow()

    fun isPaneOpen(value: Boolean) {
        _isPaneOpen.value = value
    }

}