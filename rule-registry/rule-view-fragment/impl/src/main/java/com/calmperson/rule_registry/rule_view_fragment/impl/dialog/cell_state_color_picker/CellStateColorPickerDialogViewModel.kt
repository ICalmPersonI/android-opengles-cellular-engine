package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.cell_state_color_picker

import androidx.lifecycle.ViewModel
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.color.Color.Companion.argbToColor
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTable.Companion.STATES_NUMBER
import com.calmperson.cellular_engine.rule.api.cell_state_color_table.CellStateColorTableFactory
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class CellStateColorPickerDialogViewModel @Inject constructor(
    private val cellStateColorTableFactory: CellStateColorTableFactory
) : ViewModel() {

    companion object {
        const val LINEAR_GRADIENT_VALUE_FROM = 0f
        const val LINEAR_GRADIENT_VALUE_TO = 1f
        const val LINEAR_GRADIENT_VALUE_STEP_SIZE = 0.01f
    }


    private val _linearGradientRangeSliderLeftValue: MutableStateFlow<Float> = MutableStateFlow(LINEAR_GRADIENT_VALUE_FROM)
    val linearGradientRangeSliderLeftValue: StateFlow<Float>
        get() = _linearGradientRangeSliderLeftValue

    private val _linearGradientRangeSliderRightValue: MutableStateFlow<Float> = MutableStateFlow(LINEAR_GRADIENT_VALUE_TO)
    val linearGradientRangeSliderRightValue: StateFlow<Float>
        get() = _linearGradientRangeSliderRightValue

    private val _cellStateTable: MutableStateFlow<CellStateColorTable> = run {
        val (startColor, endColor) = lerp(
            _linearGradientRangeSliderLeftValue.value,
            _linearGradientRangeSliderRightValue.value
        )
        MutableStateFlow(cellStateColorTableFactory.create(startColor, endColor))
    }
    val cellStateTable: StateFlow<CellStateColorTable>
        get() = _cellStateTable


    fun set(table: CellStateColorTable) {
        _cellStateTable.value = table
    }

    fun setLinearGradientRangeSliderLeftValue(value: Float) {
        _linearGradientRangeSliderLeftValue.value = value
    }

    fun setLinearGradientRangeSliderRightValue(value: Float) {
        _linearGradientRangeSliderRightValue.value = value
    }


    fun updateCellStateTableAt(id: Int, color: Color) {
        if (id !in 0..STATES_NUMBER) return

        _cellStateTable.value = _cellStateTable.value.set(id.toUByte(), color)
    }

    fun updateCellStateTable(startColor: Color, endColor: Color) {
        _cellStateTable.value = cellStateColorTableFactory.create(startColor, endColor)
    }

    fun lerp(startFraction: Float, endFraction: Float): Pair<Color, Color> {
        val startColor = android.graphics.Color.HSVToColor(floatArrayOf(startFraction * 360f, 1f, 1f))
        val endColor = android.graphics.Color.HSVToColor(floatArrayOf(endFraction * 360f, 1f, 1f))
        return Pair(
            argbToColor(startColor),
            argbToColor(endColor)
        )
    }

}