package com.calmperson.cellular_field_fragment.cell_state_picker

data class CellStatePickerItem(
    val stateId: UByte,
    val color: Int,
    val bounds: CellStatePickerItemBounds,
    var rippleProgress: Float = 0f
)