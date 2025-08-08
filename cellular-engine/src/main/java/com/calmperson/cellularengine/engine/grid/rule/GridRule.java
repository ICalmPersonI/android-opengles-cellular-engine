package com.calmperson.cellularengine.engine.grid.rule;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public abstract class GridRule {

    protected final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();
    public abstract void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize);
}
