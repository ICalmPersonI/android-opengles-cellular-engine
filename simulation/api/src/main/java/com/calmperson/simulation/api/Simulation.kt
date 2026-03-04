package com.calmperson.simulation.api

import com.calmperson.api.gl.color.Color
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.rule.api.Rule
import com.calmperson.simulation.api.statistics.SimulationStatisticsBroadcast

interface Simulation {
    val id: Long
    val bounds: SpatialGridBounds

    val statisticsBroadcast: SimulationStatisticsBroadcast
    val rule: Rule

    fun setColorForCell(cellStateId: UByte, color: Color)
    fun fillWithRandomColors()

    suspend fun dispose()
}