package com.calmperson.cellular_field_fragment.simulation_context_panel.panels_controller

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SimulationContextPanelPanelsController : ViewModel() {

    private val _isControlPanelOpen: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val _isEditPanelOpen: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val _isInfoPanelOpen: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val _isStatisticsPanelOpen: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val _isActionPanelOpen: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val _isDrawModePanelOpen: MutableStateFlow<Boolean> = MutableStateFlow(false)
    private val _isCellStatePickerPanel: MutableStateFlow<Boolean> = MutableStateFlow(false)

    val isControlPanelOpen: Flow<Boolean>
        get() = _isControlPanelOpen
    val isEditPanelOpen: StateFlow<Boolean>
        get() = _isEditPanelOpen
    val isInfoPanelOpen: StateFlow<Boolean>
        get() = _isInfoPanelOpen
    val isStatisticsPanelOpen: StateFlow<Boolean>
        get() = _isStatisticsPanelOpen
    val isActionPanelOpen: StateFlow<Boolean>
        get() = _isActionPanelOpen
    val isDrawModePanelOpen: StateFlow<Boolean>
        get() = _isDrawModePanelOpen
    val isCellStatePickerPanelOpen: StateFlow<Boolean>
        get() = _isCellStatePickerPanel

    fun openControlPanel() {
        _isControlPanelOpen.value = true
    }

    fun closeControlPanel() {
        _isControlPanelOpen.value = false
        _isEditPanelOpen.value = false
        _isInfoPanelOpen.value = false
        _isStatisticsPanelOpen.value = false
        _isActionPanelOpen.value = false
    }

    fun openEditPanel() {
        _isEditPanelOpen.value = true
        _isInfoPanelOpen.value = false
        _isStatisticsPanelOpen.value = false
        _isActionPanelOpen.value = false
    }

    fun closeEditPanel() {
        _isEditPanelOpen.value = false
    }

    fun openInfoPanel() {
        _isEditPanelOpen.value = false
        _isInfoPanelOpen.value = true
        _isStatisticsPanelOpen.value = false
        _isActionPanelOpen.value = false
    }

    fun closeInfoPanel() {
        _isInfoPanelOpen.value = false
    }

    fun openStatisticsPanel() {
        _isEditPanelOpen.value = false
        _isInfoPanelOpen.value = false
        _isStatisticsPanelOpen.value = true
        _isActionPanelOpen.value = false
    }

    fun closeStatisticsPanel() {
        _isStatisticsPanelOpen.value = false
    }

    fun openActionPanel() {
        _isEditPanelOpen.value = false
        _isInfoPanelOpen.value = false
        _isStatisticsPanelOpen.value = false
        _isActionPanelOpen.value = true
    }

    fun closeActionPanel() {
        _isActionPanelOpen.value = false
    }

    fun openDrawModePanel() {
        _isDrawModePanelOpen.value = true
    }

    fun closeDrawModePanel() {
        _isDrawModePanelOpen.value = false
        _isCellStatePickerPanel.value = false
    }

    fun openCellStatePickerPanel() {
        _isCellStatePickerPanel.value = true
    }

    fun closeCellStatePickerPanel() {
        _isCellStatePickerPanel.value = false
    }

}