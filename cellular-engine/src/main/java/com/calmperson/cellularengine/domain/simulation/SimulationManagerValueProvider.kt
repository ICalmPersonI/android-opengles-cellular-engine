package com.calmperson.cellularengine.domain.simulation

public interface SimulationManagerValueProvider {
    public fun get(id: Short): Simulation?
    public fun getByChunkCoords(chunkX: Int, chunkY: Int): Simulation?
    public fun get(worldX: Int, worldY: Int): Simulation?
}