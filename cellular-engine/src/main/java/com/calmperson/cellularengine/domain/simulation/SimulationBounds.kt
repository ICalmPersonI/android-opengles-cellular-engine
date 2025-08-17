package com.calmperson.cellularengine.domain.simulation

public data class SimulationBounds(
    val simulation: Simulation,
    var startChunk: Int,
    var topChunk: Int,
    var endChunk: Int,
    var bottomChunk: Int,
)