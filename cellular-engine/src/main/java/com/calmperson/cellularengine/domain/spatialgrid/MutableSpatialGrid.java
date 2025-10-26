package com.calmperson.cellularengine.domain.spatialgrid;

import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import java.util.Arrays;


public class MutableSpatialGrid extends SpatialGrid implements Mutable {

    public MutableSpatialGrid(int widthInChunks, int heightInChunks) {
        super(widthInChunks, heightInChunks);
    }

    public final void put(int x, int y, byte value) {
        int chunkX = x >> CHUNK_SIZE_LOG_2;
        int chunkY = y >> CHUNK_SIZE_LOG_2;
        int chunkIndex = chunkY * widthInChunks + chunkX;
        isDirty[chunkIndex] = true;

        int cellX = (x & (CHUNK_SIZE - 1));
        int cellY = (y & (CHUNK_SIZE - 1));

        int chunkOffset = chunkIndex << FLAT_CHUNK_SIZE_LOG_2;
        int cellOffset  = (cellY << CHUNK_SIZE_LOG_2) + cellX;
        int cellIndex   = chunkOffset + cellOffset;

        chunks[cellIndex] = value;
    }

    public final void clear() {
        Arrays.fill(isDirty, false);
        Arrays.fill(chunks, DEFAULT_DEAD_CELL_STATE);
    }

}
