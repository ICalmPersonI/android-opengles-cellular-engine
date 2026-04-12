package com.calmperson.cellular_field_fragment.event

import com.calmperson.rule.Rule
import com.calmperson.spatial_grid.api.InitialContent

data class CreateSimulationEvent(
    val name: String,
    val width: Int, val height: Int,
    val fieldInitialContent: InitialContent,
    val rule: Rule,
    val position: Position
) {
    data class Position(val x: Int, val y: Int)
}