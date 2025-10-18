package com.calmperson.cellularengine.domain.spatialgrid;

import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import java.util.Arrays;


public class MutableSpatialGrid extends SpatialGrid implements Mutable {

    public MutableSpatialGrid(byte deadCellState, int width, int height, int chunkSize) {
        super(deadCellState, width, height, chunkSize);
    }

    public final void putInChunk(int chunkIndex, int index, byte value) {
        chunks[chunkIndex][index] = value;
        isDirty[chunkIndex] = true;
    }

    public final void put(int x, int y, byte value) {
        int chunkX = x >> chunkSizeLog2;
        int chunkY = y >> chunkSizeLog2;
        int chunkIndex = chunkY * width + chunkX;
        isDirty[chunkIndex] = true;
        byte[] chunk = chunks[chunkIndex];

        int cellX = (x & (chunkSize - 1));
        int cellY = (y & (chunkSize - 1));
        int cellIndex = (cellY << chunkSizeLog2) + cellX;
        chunk[cellIndex] = value;
    }

    public final void clear() {
        Arrays.fill(isDirty, false);
        for (int i = 0; i < flatSize; i++) {
            Arrays.fill(chunks[i], deadCellState);
        }
    }

}
