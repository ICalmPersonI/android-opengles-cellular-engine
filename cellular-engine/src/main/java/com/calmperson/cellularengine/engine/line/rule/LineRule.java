package com.calmperson.cellularengine.engine.line.rule;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public interface LineRule {
    void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize);
}
