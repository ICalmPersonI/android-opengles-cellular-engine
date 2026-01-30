package com.calmperson.layout.api

import java.util.UUID

public interface SimulationBoundsProvider {
    public fun get(id: UUID): SimulationBounds?
    public fun get(x: Int, y: Int): SimulationBounds?
    public fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): List<SimulationBounds>
    public fun get(bounds: IntArray): List<SimulationBounds>
    public suspend fun swapTripleBuffer()
}