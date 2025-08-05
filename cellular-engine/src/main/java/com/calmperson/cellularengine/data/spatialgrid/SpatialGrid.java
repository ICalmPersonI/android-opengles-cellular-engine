package com.calmperson.cellularengine.data.spatialgrid;



public interface SpatialGrid {

    long getCellState(int globalX, int globalY);

    byte getValueOrDefault(int globalX, int globalY, byte def);

    byte[] getChunk(int chunkX, int chunkY);
    boolean containsChunk(int chunkX, int chunkY);

    boolean isChunkDirty(int chunkX, int chunkY);
    void markChunkClean(int chunkX, int chunkY);

    boolean isChunkStable(int chunkX, int chunkY);

    int[] getStatistic();

}
