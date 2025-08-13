package com.calmperson.cellularengine.domain.engine.core;

import static com.calmperson.cellularengine.Constants.CELL_STATE_NUMBER;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;

import java.util.Arrays;


public class UpdateBuffer {
    private final boolean[] EMPTY_IS_DIRTY_CHUNK_ARRAY;
    private final int[] EMPTY_CHUNK_STAT_ARRAY;
    private final byte[] EMPTY_CHUNK_ARRAY;

    private final int width;
    private final int height;
    private final int totalWidth;
    private final int totalHeight;
    private final int widthOffset;
    private final int heighOffset;
    private final int chunkSize;
    private final int chunkSizeLog2;

    private final byte[][] chunks;
    private final boolean[] isChunkDirty;
    private final int[][] statistic;

    public UpdateBuffer(int width, int height, int chunkSize) {
        this.width = width + 1;
        this.height = height + 1;
        this.totalWidth = width * chunkSize;
        this.totalHeight = height * chunkSize;
        this.widthOffset = width / 2;
        this.heighOffset = height / 2;
        this.chunkSize = chunkSize;
        this.chunkSizeLog2 = CHUNK_SIZE_LOG_2;

        this.chunks = new byte[this.width * this.height][chunkSize * chunkSize];
        this.isChunkDirty = new boolean[this.width * this.height];
        this.statistic = new int[this.width * this.height][CELL_STATE_NUMBER];

        this.EMPTY_IS_DIRTY_CHUNK_ARRAY = new boolean[this.width * this.height];
        this.EMPTY_CHUNK_STAT_ARRAY = new int[CELL_STATE_NUMBER];
        this.EMPTY_CHUNK_ARRAY = new byte[chunkSize * chunkSize];
        Arrays.fill(EMPTY_CHUNK_ARRAY, DEAD_CELL);

        clear(true);
    }

    public final void put(int worldX, int worldY, byte value) {
        int chunkX = (worldX >> chunkSizeLog2) + widthOffset;
        int chunkY = (worldY >> chunkSizeLog2) + heighOffset;
        if (chunkX < 0 || chunkX >= totalWidth || chunkY < 0 || chunkY >= totalHeight) return;
        int chunkIndex = chunkY * width + chunkX;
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
        for (int i = 0; i < this.width * this.height; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
            this.statistic[i] = sourceStatistic[i];
            this.chunks[i] = source[i];
        }
    }

    public final void clear(boolean clearChunks) {
        System.arraycopy(EMPTY_IS_DIRTY_CHUNK_ARRAY, 0, isChunkDirty, 0, this.width * this.height);
        for (int i = 0; i < this.width * this.height; i++) {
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
