package com.calmperson.api.simulation

public interface SimulationBoundsProvider {
    public fun get(id: Short): SimulationBounds?
    public fun get(worldX: Int, worldY: Int): SimulationBounds?
    public fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): List<SimulationBounds>
    public fun swapTripleBuffer()
}