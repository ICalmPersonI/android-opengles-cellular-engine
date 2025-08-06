package com.calmperson.cellularengine.rule;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public interface Collector {
    void collect(SpatialGrid grid, int chunkX, int chunkY);
    long[] getBuffer();
    int getBufferSize();
    void clear();
}
