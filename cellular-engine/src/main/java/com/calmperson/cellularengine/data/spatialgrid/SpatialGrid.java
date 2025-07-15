package com.calmperson.cellularengine.data.spatialgrid;

import it.unimi.dsi.fastutil.longs.Long2BooleanMap;

public interface SpatialGrid {
    boolean get(int x, int y);
    boolean[] getChunk(int x, int y);
    boolean[] getChunk(long key);
    boolean containsChunk(int x, int y);
    boolean containsChunk(long key);
    Long2BooleanMap getAll();
}
