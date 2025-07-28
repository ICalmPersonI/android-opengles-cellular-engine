package com.calmperson.cellularengine.data.spatialgrid;


public interface SpatialGrid {
    short getValue(int globalX, int globalY);
    short getValueOrDefault(int globalX, int globalY, short def);

    SpatialGridChunk getChunk(int chunkX, int chunkY);
    SpatialGridChunk getChunk(long key);
    boolean containsChunk(int chunkX, int chunkY);
    boolean containsChunk(long key);

    long[] getChunkKeys();
}
