package com.calmperson.cellularengine.engine.grid;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.engine.core.CandidateSelector;

public interface GridCandidateSelector extends CandidateSelector {
    void select(SpatialGrid grid, int chunkX, int chunkY);
}
