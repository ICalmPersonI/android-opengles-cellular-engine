package com.calmperson.cellularengine.domain.simulation.lookuptable;


import com.calmperson.cellularengine.domain.simulation.model.SimulationBounds;

public interface SimulationLookupTable {
    SimulationBounds get(int worldX, int worldY);
    SimulationBounds getByChunk(int chunkX, int chunkY);
    boolean isOverlapping(short simulationId, int start, int top, int end, int bottom);
}
