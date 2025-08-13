package com.calmperson.cellularengine.domain.engine.grid;

import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.engine.core.CandidateSelector;

public interface GridCandidateSelector extends CandidateSelector {
    void select(SpatialGrid grid, int chunkX, int chunkY);
}
