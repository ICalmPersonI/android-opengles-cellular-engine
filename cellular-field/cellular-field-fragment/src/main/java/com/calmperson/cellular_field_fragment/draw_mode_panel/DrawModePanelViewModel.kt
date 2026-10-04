package com.calmperson.cellular_field_fragment.draw_mode_panel

import androidx.lifecycle.ViewModel
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_engine.rule.api.RuleStructPacker.packStruct
import com.calmperson.cellular_field_fragment.draw_mode_panel.cell_state_struct.CellStateStructItemState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlin.collections.map
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
class DrawModePanelViewModel : ViewModel() {

    companion object {
        const val CELL_BRUSH_SIZE_SLIDER_VALUE_FROM = 1f
        const val CELL_BRUSH_SIZE_SLIDER_VALUE_TO = 10f
        const val CELL_BRUSH_SIZE_SLIDER_VALUE_STEP_SIZE = 1f
    }

    private val _cellStateStruct: MutableStateFlow<List<CellStateStructItemState>> = MutableStateFlow(emptyList())
    val cellStateStruct: StateFlow<List<CellStateStructItemState>>
        get() = _cellStateStruct.asStateFlow()

    private val _cellBrushSizeSliderValue: MutableStateFlow<Float> = MutableStateFlow(1f)
    val cellBrushSizeSliderValue: StateFlow<Float>
        get() = _cellBrushSizeSliderValue.asStateFlow()

    fun setCellBrushSizeSliderValue(value: Float) {
        _cellBrushSizeSliderValue.value = value
    }

    fun updateCellStateStruct(struct: Rule.Commited.StateStruct) {
        _cellStateStruct.value = struct.fields.map {
            CellStateStructItemState(
                id = Uuid.random(),
                name = it.name,
                range = it.valueRange,
                value = it.valueRange.first
            )
        }
    }

    fun updateCellStateStructField(position: Int, value: Int) {
        _cellStateStruct.value = _cellStateStruct.value.toMutableList().also { list ->
            list[position] = list[position].copy(value = value)
        }
    }

    fun packStructState(rule: Rule.Commited): UByte {
        val values = cellStateStruct.value.map(CellStateStructItemState::value)
        return rule.packStruct(values)
    }

}