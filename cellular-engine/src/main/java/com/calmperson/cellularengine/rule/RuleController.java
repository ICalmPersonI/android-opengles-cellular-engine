package com.calmperson.cellularengine.rule;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public interface RuleController {

    void applyToChunks(SpatialGrid source, Collector collector, int start, int end, int step);
    void applyToChunksBorders(SpatialGrid source, int start, int end);
}
