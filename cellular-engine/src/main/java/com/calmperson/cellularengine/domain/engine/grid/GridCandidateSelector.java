package com.calmperson.cellularengine.domain.engine.grid;

import com.calmperson.cellularengine.domain.engine.CandidateSelector;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;

public interface GridCandidateSelector extends CandidateSelector {
    void select(SpatialGrid grid, int chunkX, int chunkY);
}
