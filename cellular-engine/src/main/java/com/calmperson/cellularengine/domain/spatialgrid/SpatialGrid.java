package com.calmperson.cellularengine.domain.spatialgrid;



public interface SpatialGrid {

    long getCellState(int worldX, int worldY);

    byte getValueOrDefault(int worldX, int worldY, byte def);

    byte[] getChunk(int chunkX, int chunkY);
    boolean containsChunk(int chunkX, int chunkY);

    boolean isChunkDirty(int chunkX, int chunkY);
    void markChunkClean(int chunkX, int chunkY);

    boolean isChunkStable(int chunkX, int chunkY);

    int[] summaryStatistic();

}
