package com.calmperson.cellularengine.contoller;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid;

import java.util.Arrays;


public class UpdateBuffer {

    private final short[] EMPTY_CHUNK_ARRAY;
    private final boolean[] EMPTY_IS_DIRTY_CHUNK_ARRAY;

    private final short[][] chunks;
    private final int size;
    private final int chunkSize;
    private final int chunkSizeLog2;
    private final int offset;

    private final boolean[] isChunkDirty;

    public UpdateBuffer(int size, int chunkSize) {
        this.size = size + 1;
        this.chunkSize = chunkSize;
        this.chunkSizeLog2 = (int) (Math.log(chunkSize) / Math.log(2));
        this.chunks = new short[this.size * this.size][chunkSize * chunkSize];
        this.offset = size / 2;

        this.isChunkDirty = new boolean[this.size * this.size];

        this.EMPTY_CHUNK_ARRAY = new short[chunkSize * chunkSize];
        Arrays.fill(EMPTY_CHUNK_ARRAY, DEAD_CELL);
        this.EMPTY_IS_DIRTY_CHUNK_ARRAY = new boolean[this.size * this.size];
        Arrays.fill(EMPTY_IS_DIRTY_CHUNK_ARRAY, false);
        clear();
    }

    public final void put(int globalX, int globalY, short value) {
        int chunkX = (globalX >> chunkSizeLog2) + offset;
        int chunkY = (globalY >> chunkSizeLog2) + offset;
        int chunkIndex = chunkY * size + chunkX;
        short[] chunk = chunks[chunkIndex];

        int cellX = (globalX & (chunkSize - 1));
        int cellY = (globalY & (chunkSize - 1));
        chunk[(cellY << chunkSizeLog2) + cellX] = value;
        isChunkDirty[chunkIndex] = true;
    }

    public final void clear() {
        System.arraycopy(EMPTY_IS_DIRTY_CHUNK_ARRAY, 0, isChunkDirty, 0, this.size * this.size);
        for (int i = 0; i < size * size; i++) {
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
        }
    }

    public final void copyFrom(MutableSpatialGrid from) {
        Arrays.fill(isChunkDirty, true);

        short[][] source = from.getChunks();
        for (int i = 0; i < size * size; i++) {
            System.arraycopy(source[i], 0, this.chunks[i], 0, chunkSize * chunkSize);
        }
    }

    public final short[][] getChunks() {
        return chunks;
    }

    public final boolean isDirty(int chunkIndex) {
        return isChunkDirty[chunkIndex];
    }
}
