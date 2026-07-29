package com.calmperson.cellular_field_fragment.cellular_field_context_panel.settings_page

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CellularFieldSettingsPageViewModel : ViewModel() {

    private val _isSimulationFramesEnabled: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val isSimulationFramesEnabled: StateFlow<Boolean>
        get() = _isSimulationFramesEnabled.asStateFlow()

    private val _isGridEnabled: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isGridEnabled: StateFlow<Boolean>
        get() = _isGridEnabled.asStateFlow()

    private val _isDebugInformationEnabled: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val isDebugInformationEnabled: StateFlow<Boolean>
        get() = _isDebugInformationEnabled.asStateFlow()

    private val _cellularFieldFrequencyScaleFactor: MutableStateFlow<Float> = MutableStateFlow(1f)
    val cellularFieldFrequencyScaleFactor: StateFlow<Float>
        get() = _cellularFieldFrequencyScaleFactor.asStateFlow()

    fun isSimulationFramesEnabled(value: Boolean) {
        _isSimulationFramesEnabled.value = value
    }

    fun isGridEnabled(value: Boolean) {
        _isGridEnabled.value = value
    }

    fun isDebugInformationEnabled(value: Boolean) {
        _isDebugInformationEnabled.value = value
    }

    fun setCellularFieldFrequencyScale(factor: Float) {
        _cellularFieldFrequencyScaleFactor.value = factor
    }

}