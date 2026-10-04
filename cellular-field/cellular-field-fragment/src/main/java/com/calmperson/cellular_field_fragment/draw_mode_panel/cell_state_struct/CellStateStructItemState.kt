package com.calmperson.cellular_field_fragment.draw_mode_panel.cell_state_struct

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class CellStateStructItemState(
    val id: Uuid,
    val name: String,
    val range: IntRange,
    val value: Int
)