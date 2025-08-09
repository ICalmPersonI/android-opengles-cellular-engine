package com.calmperson.cellularengine.engine.grid.rule;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public abstract class GridRule {
    public abstract void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize);
}
