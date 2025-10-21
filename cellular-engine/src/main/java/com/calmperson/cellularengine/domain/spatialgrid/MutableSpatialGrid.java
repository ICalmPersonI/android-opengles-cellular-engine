package com.calmperson.cellularengine.domain.spatialgrid;

import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import java.util.Arrays;


public class MutableSpatialGrid extends SpatialGrid implements Mutable {

    public MutableSpatialGrid(byte deadCellState, int width, int height, int chunkSize) {
        super(deadCellState, width, height, chunkSize);
    }

    public final void putInChunk(int chunkIndex, int index, byte value) {
        chunks[chunkIndex][index] = value;
        if (!isDirty[chunkIndex]) {
            isDirty[chunkIndex] = true;
        }
    }

    public final void put(int x, int y, byte value) {
        int chunkX = x >> chunkSizeLog2;
        int chunkY = y >> chunkSizeLog2;
        int chunkIndex = chunkY * widthInChunks + chunkX;
        if (!isDirty[chunkIndex]) {
            isDirty[chunkIndex] = true;
        }
        byte[] chunk = chunks[chunkIndex];

        int cellX = (x & (chunkSize - 1));
        int cellY = (y & (chunkSize - 1));
        int cellIndex = (cellY << chunkSizeLog2) + cellX;
        chunk[cellIndex] = value;
    }

    public final void clear() {
        Arrays.fill(isDirty, false);
        for (int i = 0; i < flatInChunksSize; i++) {
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, flatChunkSize);
        }
    }

}
