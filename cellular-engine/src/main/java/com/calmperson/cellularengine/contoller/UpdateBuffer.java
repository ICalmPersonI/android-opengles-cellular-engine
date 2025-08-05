package com.calmperson.cellularengine.contoller;

import static com.calmperson.cellularengine.Constants.CELL_STATE_NUMBER;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid;

import java.util.Arrays;


public class UpdateBuffer {

    private final byte[] EMPTY_CHUNK_ARRAY;
    private final boolean[] EMPTY_IS_DIRTY_CHUNK_ARRAY;
    private final int[] EMPTY_CHUNK_STAT_ARRAY;

    private final byte[][] chunks;
    private final int size;
    private final int chunkSize;
    private final int chunkSizeLog2;
    private final int offset;

    private final boolean[] isChunkDirty;

    private final int[][] statistic;

    public UpdateBuffer(int size, int chunkSize) {
        this.size = size + 1;
        this.chunkSize = chunkSize;
        this.chunkSizeLog2 = (int) (Math.log(chunkSize) / Math.log(2));
        this.chunks = new byte[this.size * this.size][chunkSize * chunkSize];
        this.offset = size / 2;

        this.isChunkDirty = new boolean[this.size * this.size];

        this.statistic = new int[this.size * this.size][CELL_STATE_NUMBER];

        this.EMPTY_CHUNK_ARRAY = new byte[chunkSize * chunkSize];
        Arrays.fill(EMPTY_CHUNK_ARRAY, DEAD_CELL);
        this.EMPTY_IS_DIRTY_CHUNK_ARRAY = new boolean[this.size * this.size];
        Arrays.fill(EMPTY_IS_DIRTY_CHUNK_ARRAY, false);
        this.EMPTY_CHUNK_STAT_ARRAY = new int[CELL_STATE_NUMBER];
        clear();
    }

    public final void put(int globalX, int globalY, byte value) {
        int chunkX = (globalX >> chunkSizeLog2) + offset;
        int chunkY = (globalY >> chunkSizeLog2) + offset;
        int chunkIndex = chunkY * size + chunkX;
        byte[] chunk = chunks[chunkIndex];

        int cellX = (globalX & (chunkSize - 1));
        int cellY = (globalY & (chunkSize - 1));
        chunk[(cellY << chunkSizeLog2) + cellX] = value;
        if (!isChunkDirty[chunkIndex]) {
            isChunkDirty[chunkIndex] = true;
        }
        statistic[chunkIndex][value]++;
    }

    public final void clear() {
        System.arraycopy(EMPTY_IS_DIRTY_CHUNK_ARRAY, 0, isChunkDirty, 0, this.size * this.size);
        for (int i = 0; i < size * size; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
        }
    }

    public final void copyFrom(MutableSpatialGrid from) {
        Arrays.fill(isChunkDirty, true);
        byte[][] source = from.getChunks();
        for (int i = 0; i < size * size; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
            for (int j = 0; j < chunkSize * chunkSize; j++) {
                this.chunks[i][j] = source[i][j];
                statistic[i][source[i][j]]++;
            }
            //System.arraycopy(source[i], 0, this.chunks[i], 0, chunkSize * chunkSize);
        }
    }

    public final byte[][] getChunks() {
        return chunks;
    }

    public final int[][] getStatistic() {
        return statistic;
    }

    public final boolean isDirty(int chunkIndex) {
        return isChunkDirty[chunkIndex];
    }
}
