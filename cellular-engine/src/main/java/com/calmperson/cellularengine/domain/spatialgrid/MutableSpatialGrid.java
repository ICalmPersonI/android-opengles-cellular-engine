package com.calmperson.cellularengine.domain.spatialgrid;

import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import java.util.Arrays;


public class MutableSpatialGrid extends SpatialGrid implements Mutable {

    public MutableSpatialGrid(byte deadCellState, int width, int height, int chunkSize) {
        super(deadCellState, width, height, chunkSize);
    }

    public final void put(int x, int y, byte value) {
        int chunkX = x >> chunkSizeLog2;
        int chunkY = y >> chunkSizeLog2;
        int chunkIndex = chunkY * widthInChunks + chunkX;
        if (!isDirty[chunkIndex]) {
            isDirty[chunkIndex] = true;
        }

        int cellX = (x & (chunkSize - 1));
        int cellY = (y & (chunkSize - 1));
        int chunkOffset = chunkIndex << (chunkSizeLog2 * 2);
        int cellOffset  = (cellY << chunkSizeLog2) + cellX;
        int cellIndex   = chunkOffset + cellOffset;
        chunks[cellIndex] = value;
    }

    public final void clear() {
        Arrays.fill(isDirty, false);
        Arrays.fill(chunks, deadCellState);
    }

}
