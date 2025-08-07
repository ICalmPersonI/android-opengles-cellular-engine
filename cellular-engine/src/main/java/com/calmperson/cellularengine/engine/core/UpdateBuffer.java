package com.calmperson.cellularengine.engine.core;

import static com.calmperson.cellularengine.Constants.CELL_STATE_NUMBER;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;


public abstract class UpdateBuffer {
    protected final boolean[] EMPTY_IS_DIRTY_CHUNK_ARRAY;
    protected final int[] EMPTY_CHUNK_STAT_ARRAY;

    protected final byte[][] chunks;
    protected final boolean[] isChunkDirty;
    protected final int[][] statistic;

    protected final int size;
    protected final int chunkSize;
    protected final int chunkSizeLog2;
    protected final int offset;

    public UpdateBuffer(int size, int chunkSize) {
        this.size = size + 1;
        this.chunkSize = chunkSize;
        this.chunkSizeLog2 = CHUNK_SIZE_LOG_2;
        this.offset = size / 2;

        this.chunks = new byte[this.size * this.size][chunkSize * chunkSize];
        this.isChunkDirty = new boolean[this.size * this.size];
        this.statistic = new int[this.size * this.size][CELL_STATE_NUMBER];

        this.EMPTY_IS_DIRTY_CHUNK_ARRAY = new boolean[this.size * this.size];
        this.EMPTY_CHUNK_STAT_ARRAY = new int[CELL_STATE_NUMBER];
    }

    public final void put(int worldX, int worldY, byte value) {
        int chunkX = (worldX >> chunkSizeLog2) + offset;
        int chunkY = (worldY >> chunkSizeLog2) + offset;
        int chunkIndex = chunkY * size + chunkX;
        byte[] chunk = chunks[chunkIndex];

        int cellX = (worldX & (chunkSize - 1));
        int cellY = (worldY & (chunkSize - 1));
        chunk[(cellY << chunkSizeLog2) + cellX] = value;
        if (!isChunkDirty[chunkIndex]) {
            isChunkDirty[chunkIndex] = true;
        }
        statistic[chunkIndex][value]++;
    }

    public abstract void clear();

    public final byte[][] getChunks() { return chunks; }
    public final int[][] getStatistic() {
        return statistic;
    }
    public final boolean isDirty(int chunkIndex) {
        return isChunkDirty[chunkIndex];
    }
}
