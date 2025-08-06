package com.calmperson.cellularengine.rule.model;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public interface Rule {
    void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize);
}
