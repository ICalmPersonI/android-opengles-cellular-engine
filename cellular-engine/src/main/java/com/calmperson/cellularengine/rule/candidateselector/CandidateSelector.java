package com.calmperson.cellularengine.rule.candidateselector;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public interface CandidateSelector {
    void select(SpatialGrid grid, int chunkX, int chunkY);
    long[] getBuffer();
    int getBufferSize();
    void clear();
}
