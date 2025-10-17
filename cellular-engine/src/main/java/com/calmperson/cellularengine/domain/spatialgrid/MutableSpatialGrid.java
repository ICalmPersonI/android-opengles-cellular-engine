package com.calmperson.cellularengine.domain.spatialgrid;

import com.calmperson.cellularengine.domain.triplebuffer.Mutable;



public class MutableSpatialGrid extends SpatialGrid implements Mutable {

    public MutableSpatialGrid(byte deadCellState, int width, int height, int chunkSize) {
        super(deadCellState, width, height, chunkSize);
        clear();
    }

    public final void put(int chunkX, int chunkY, int i, byte value) {
        byte[] chunk = getChunk(chunkX, chunkY);
        chunk[i] = value;
        isDirty[chunkY * width + chunkX] = true;
    }

    public final void put(int x, int y, byte value) {
        int chunkX = x >> chunkSizeLog2;
        int chunkY = y >> chunkSizeLog2;
        if (chunkX < 0 || chunkY < 0 || chunkX >= width || chunkY >= height) return;
        int chunkIndex = chunkY * width + chunkX;
        isDirty[chunkIndex] = true;
        byte[] chunk = chunks[chunkIndex];

        int cellX = (x & (chunkSize - 1));
        int cellY = (y & (chunkSize - 1));
        int cellIndex = (cellY << chunkSizeLog2) + cellX;
        chunk[cellIndex] = value;
    }

    public final void clear() {
        System.arraycopy(EMPTY_IS_DIRTY_ARRAY, 0, isDirty, 0, width * height);
        for (int i = 0; i < width * height; i++) {
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
        }
    }

}
