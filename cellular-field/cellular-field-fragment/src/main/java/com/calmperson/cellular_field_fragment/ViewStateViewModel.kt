package com.calmperson.cellular_field_fragment

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ViewStateViewModel : ViewModel() {

    private val _isSimulationContextPanelViewPagerOpen: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val _isSettingsPanelOpen: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val isSimulationContextPanelViewPagerOpen: StateFlow<Boolean>
        get() = _isSimulationContextPanelViewPagerOpen
    val isSettingsPanelOpen: StateFlow<Boolean>
        get() = _isSettingsPanelOpen


    val cellBrushSize: MutableStateFlow<Int> = MutableStateFlow(1)
    val simulationFrequencyScale: MutableStateFlow<Int> = MutableStateFlow(1)

    private val _selectedCellStateId: MutableStateFlow<Int> = MutableStateFlow(1)
    val selectedCellStateId: StateFlow<Int>
        get() = _selectedCellStateId


    fun openSettingsPanel() {
        _isSettingsPanelOpen.value = true
    }

    fun closeSettingsPanel() {
        _isSettingsPanelOpen.value = false
    }

    fun openSimulationContextPanelViewPager() {
        _isSimulationContextPanelViewPagerOpen.value = true
    }

    fun closeSimulationContextPanelViewPager() {
        _isSimulationContextPanelViewPagerOpen.value = false
    }
}