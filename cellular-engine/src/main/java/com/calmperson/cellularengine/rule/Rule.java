package com.calmperson.cellularengine.rule;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

public interface Rule {
    void step(SpatialGrid currentGen, LongOpenHashSet candidates);
}
