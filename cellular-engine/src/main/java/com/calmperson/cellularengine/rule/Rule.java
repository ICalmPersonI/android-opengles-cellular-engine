package com.calmperson.cellularengine.rule;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public interface Rule {
    void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize);
}
