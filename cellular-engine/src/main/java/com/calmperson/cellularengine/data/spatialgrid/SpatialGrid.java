package com.calmperson.cellularengine.data.spatialgrid;



public interface SpatialGrid {
    short getValue(int globalX, int globalY);
    short getValueOrDefault(int globalX, int globalY, short def);

    short[] getChunk(int chunkX, int chunkY);
    short[] getChunk(long key);
    boolean containsChunk(int chunkX, int chunkY);
    boolean containsChunk(long key);

    boolean isChunkDirty(int chunkX, int chunkY);
    void markChunkClean(int chunkX, int chunkY);

    boolean isChunkDead(int chunkX, int chunkY);

    boolean isChunkStable(int chunkX, int chunkY);

    long getOccupiedCellCount();
}
