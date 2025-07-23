package com.calmperson.cellularengine.data.spatialgrid;

import com.calmperson.cellularengine.data.tilearray.TileArray;

public interface SpatialGrid {
    short getValue(int globalX, int globalY);
    short getValueOrDefault(int globalX, int globalY, short def);

    short[] getChunk(int chunkX, int chunkY);
    short[] getChunk(long key);
    boolean containsChunk(int chunkX, int chunkY);
    boolean containsChunk(long key);
    boolean isChunkDirty(int chunkX, int chunkY);
    void markChunkClean(int chunkX, int chunkY);

    TileArray getCells();
}
