package com.calmperson.cellularengine.data.spatialgrid;

import com.calmperson.cellularengine.data.tilearray.TileArray;

public interface SpatialGrid {
    long getValue(int globalX, int globalY);
    long getValueOrDefault(int globalX, int globalY, long d);

    long[] getChunk(int chunkX, int chunkY);
    long[] getChunk(long key);
    boolean containsChunk(int chunkX, int chunkY);
    boolean containsChunk(long key);

    TileArray getCells();
}
