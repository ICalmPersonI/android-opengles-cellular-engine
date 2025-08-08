package com.calmperson.cellularengine.engine.core;

import static com.calmperson.cellularengine.Constants.CELL_STATE_NUMBER;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE;

import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid;

import java.util.Arrays;


public class UpdateBuffer {
    protected final boolean[] EMPTY_IS_DIRTY_CHUNK_ARRAY;
    protected final int[] EMPTY_CHUNK_STAT_ARRAY;
    private final byte[] EMPTY_CHUNK_ARRAY;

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
        this.EMPTY_CHUNK_ARRAY = new byte[chunkSize * chunkSize];
        Arrays.fill(EMPTY_CHUNK_ARRAY, DEAD_CELL);

        clear(true);
    }

    public final void put(int worldX, int worldY, byte value) {
        int chunkX = (worldX >> chunkSizeLog2) + offset;
        int chunkY = (worldY >> chunkSizeLog2) + offset;
        if (chunkX < 0 || chunkX >= SPATIAL_GRID_SIZE || chunkY < 0 || chunkY >= SPATIAL_GRID_SIZE) return;
        int chunkIndex = chunkY * size + chunkX;
        byte[] chunk = chunks[chunkIndex];

        int cellX = (worldX & (chunkSize - 1));
        int cellY = (worldY & (chunkSize - 1));
        int cellIndex = (cellY << chunkSizeLog2) + cellX;
        if (chunk[cellIndex] != value) {
            statistic[chunkIndex][value]++;
        }
        chunk[cellIndex] = value;
        if (!isChunkDirty[chunkIndex]) {
            isChunkDirty[chunkIndex] = true;
        }
    }

    public final void copyFrom(MutableSpatialGrid from) {
        Arrays.fill(isChunkDirty, true);
        byte[][] source = from.getChunks();
        int[][] sourceStatistic = from.getStatistic();
        for (int i = 0; i < size * size; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
            this.statistic[i] = sourceStatistic[i];
            this.chunks[i] = source[i];
        }
    }

    public final void clear(boolean clearChunks) {
        System.arraycopy(EMPTY_IS_DIRTY_CHUNK_ARRAY, 0, isChunkDirty, 0, this.size * this.size);
        for (int i = 0; i < size * size; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
            if (clearChunks) {
                System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
            }
        }
    }

    public final byte[][] getChunks() { return chunks; }
    public final int[][] getStatistic() {
        return statistic;
    }
    public final boolean isDirty(int chunkIndex) {
        return isChunkDirty[chunkIndex];
    }
}
