package com.calmperson.cellularengine.data.spatialgrid;

import it.unimi.dsi.fastutil.longs.Long2LongMap;

public interface SpatialGrid {
    long get(int x, int y);
    long get(long key);
    long[] getChunk(int x, int y);
    long[] getChunk(long key);
    boolean containsChunk(int x, int y);
    boolean containsChunk(long key);
    boolean containsValue(int x, int y);
    boolean containsValue(long key);
    Long2LongMap getAll();
}
