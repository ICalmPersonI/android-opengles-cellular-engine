package com.calmperson.cellularengine.engine.grid.rule;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public interface GridRule {
    void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize);
}
