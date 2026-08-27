package com.calmperson.cell_state_picker

internal data class CellStatePickerItem(
    val id: Int,
    val color: Int,
    val bounds: CellStatePickerItemBounds,
    var rippleProgress: Float = 0f
)