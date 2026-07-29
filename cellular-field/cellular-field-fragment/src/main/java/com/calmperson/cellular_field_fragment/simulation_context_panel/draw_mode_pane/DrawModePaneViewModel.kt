package com.calmperson.cellular_field_fragment.simulation_context_panel.draw_mode_pane

import android.graphics.Color
import androidx.lifecycle.ViewModel
import com.calmperson.cellular_field_fragment.cell_state_picker.CellStatePickerValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DrawModePaneViewModel : ViewModel() {

    private val _isDrawModeEnabled: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val isDrawModeEnabled: StateFlow<Boolean>
        get() = _isDrawModeEnabled.asStateFlow()

    private val _cellBrushSizeSliderValue: MutableStateFlow<Float> = MutableStateFlow(1f)
    val cellBrushSizeSliderValue: StateFlow<Float>
        get() = _cellBrushSizeSliderValue.asStateFlow()

    private val _cellStatePickerValue: MutableStateFlow<CellStatePickerValue> = MutableStateFlow(
        CellStatePickerValue(0, Color.WHITE)
    )
    val cellStatePickerValue: StateFlow<CellStatePickerValue>
        get() = _cellStatePickerValue.asStateFlow()


    fun isDrawModeEnabled(value: Boolean) {
        _isDrawModeEnabled.value = value
    }

    fun setCellBrushSizeSliderValue(value: Float) {
        _cellBrushSizeSliderValue.value = value
    }

    fun setCellStatePickerValue(value: CellStatePickerValue) {
        _cellStatePickerValue.value = value
    }


}