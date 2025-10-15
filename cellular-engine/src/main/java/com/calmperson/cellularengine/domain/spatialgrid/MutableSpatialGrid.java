package com.calmperson.cellularengine.domain.spatialgrid;

import com.calmperson.cellularengine.domain.triplebuffer.Mutable;



public class MutableSpatialGrid extends SpatialGrid implements Mutable {
    private final boolean[] EMPTY_HAS_CHANGED_CHUNK_ARRAY;

    private final boolean[] hasChanged;

    public MutableSpatialGrid(byte deadCellState, int width, int height, int chunkSize) {
        super(deadCellState, width, height, chunkSize);
        this.hasChanged = new boolean[this.width * this.height];
        this.EMPTY_HAS_CHANGED_CHUNK_ARRAY = new boolean[this.width * this.height];
        clear(true);
    }

    public final void put(int x, int y, byte value) {
        int chunkX = x >> chunkSizeLog2;
        int chunkY = y >> chunkSizeLog2;
        if (chunkX < 0 || chunkY < 0 || chunkX >= width || chunkY >= height) return;
        int chunkIndex = chunkY * width + chunkX;
        byte[] chunk = chunks[chunkIndex];

        int cellX = (x & (chunkSize - 1));
        int cellY = (y & (chunkSize - 1));
        int cellIndex = (cellY << chunkSizeLog2) + cellX;
        if (chunk[cellIndex] != value) {
            statistic[chunkIndex][value]++;
        }
        chunk[cellIndex] = value;
        if (!hasChanged[chunkIndex]) {
            hasChanged[chunkIndex] = true;
        }
    }

    /*
    public final void copyFrom(SpatialGrid from) {
        Arrays.fill(hasChanged, true);
        byte[][] source = from.getChunks();
        int[][] sourceStatistic = from.getStatistic();
        for (int i = 0; i < this.width * this.height; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
            this.statistic[i] = sourceStatistic[i];
            this.chunks[i] = source[i];
        }
    }

     */

    public final void clear(boolean clearChunks) {
        System.arraycopy(EMPTY_HAS_CHANGED_CHUNK_ARRAY, 0, hasChanged, 0, this.width * this.height);
        for (int i = 0; i < this.width * this.height; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
            if (clearChunks) {
                System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
            }
        }
    }

    public final boolean hasChanged(int chunkIndex) {
        return hasChanged[chunkIndex];
    }
}
