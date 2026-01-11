package com.calmperson.api.core.scene

import java.util.UUID

public interface SimulationBoundsProvider {
    public fun get(id: UUID): SimulationBounds?
    public fun get(worldX: Int, worldY: Int): SimulationBounds?
    public fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): List<SimulationBounds>
    public fun get(bounds: IntArray): List<SimulationBounds>
    public fun swapTripleBuffer()
}