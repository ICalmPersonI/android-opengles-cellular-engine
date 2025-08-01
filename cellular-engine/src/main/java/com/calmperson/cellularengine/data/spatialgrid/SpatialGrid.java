package com.calmperson.cellularengine.data.spatialgrid;



public interface SpatialGrid {
    long countNeighbors(int globalX, int globalY);

    short getValueOrDefault(int globalX, int globalY, short def);

    short[] getChunk(int chunkX, int chunkY);
    boolean containsChunk(int chunkX, int chunkY);

    boolean isChunkDirty(int chunkX, int chunkY);
    void markChunkClean(int chunkX, int chunkY);

    boolean isChunkDead(int chunkX, int chunkY);

    boolean isChunkStable(int chunkX, int chunkY);

    long getOccupiedCellCount();
}
