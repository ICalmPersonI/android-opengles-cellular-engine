package com.calmperson.simulation.api

import com.calmperson.spatial_grid.api.SpatialGridContent
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
interface Simulation {
    val id: Long
    val name: String
    val width: Int
    val height: Int

    val ruleId: Uuid

    val initialFieldContent: SpatialGridContent
    val initPositionX: Int
    val initPositionY: Int

    fun copy(
        name: String,
        initialFieldContent: SpatialGridContent,
        ruleId: Uuid
    ): Simulation

}