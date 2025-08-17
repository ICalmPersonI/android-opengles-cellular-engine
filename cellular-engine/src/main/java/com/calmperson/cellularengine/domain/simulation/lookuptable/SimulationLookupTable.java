package com.calmperson.cellularengine.domain.simulation.lookuptable;


import com.calmperson.cellularengine.domain.simulation.SimulationBounds;

public interface SimulationLookupTable {

    SimulationBounds get(int worldX, int worldY);
    SimulationBounds getByChunk(int chunkX, int chunkY);

}
