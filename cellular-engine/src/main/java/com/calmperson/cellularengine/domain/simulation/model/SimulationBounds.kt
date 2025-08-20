package com.calmperson.cellularengine.domain.simulation.model

public data class SimulationBounds(
    val simulationId: Short,
    var centerChunkX: Int = 0,
    var centerChunkY: Int = 0,
    var startChunk: Int = 0,
    var topChunk: Int = 0,
    var endChunk: Int = 0,
    var bottomChunk: Int = 0,
)