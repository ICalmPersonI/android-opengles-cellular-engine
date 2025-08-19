package com.calmperson.cellularengine.domain.simulation.model

public data class SimulationBounds(
    val simulationId: Short,
    var startChunk: Int,
    var topChunk: Int,
    var endChunk: Int,
    var bottomChunk: Int,
)