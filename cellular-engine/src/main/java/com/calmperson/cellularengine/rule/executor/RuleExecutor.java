package com.calmperson.cellularengine.rule.executor;


import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.rule.Rule;


public abstract class RuleExecutor {

    protected final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();

    protected final Rule rule;
    protected final long[] buffer;
    protected final boolean[] wasAdded;
    private final boolean[] EMPTY_WAS_ADDED_ARRAY;
    protected int bIndex;

    public RuleExecutor(Rule rule, int bufferSize) {
        this.rule = rule;
        this.buffer = new long[bufferSize];
        this.wasAdded = new boolean[CHUNK_SIZE * CHUNK_SIZE];
        this.EMPTY_WAS_ADDED_ARRAY = new boolean[CHUNK_SIZE * CHUNK_SIZE];
        this.bIndex = 0;
    }

    public abstract void executeChunkBorders(SpatialGrid source, int start, int end);
    public abstract void executeInnerChunkArea(SpatialGrid source, int start, int end, int step);

    protected void clearWasAddedArray() {
        System.arraycopy(EMPTY_WAS_ADDED_ARRAY, 0, wasAdded, 0, CHUNK_SIZE * CHUNK_SIZE);
    }


}
