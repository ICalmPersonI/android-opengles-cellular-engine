package com.calmperson.cellular_field_fragment

import com.calmperson.rule.Rule
import com.calmperson.spatial_grid.api.InitialContent

data class CreateSimulationEvent(
    val eventId: Long,
    val name: String,
    val width: Int, val height: Int,
    val fieldInitialContent: InitialContent,
    val rule: Rule,
    val posX: Int, val posY: Int
)