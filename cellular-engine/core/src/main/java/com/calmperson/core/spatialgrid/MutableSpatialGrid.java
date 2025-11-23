package com.calmperson.core.spatialgrid;

import com.calmperson.core.triplebuffer.Mutable;
import com.calmperson.spatial_grid_processor.SpatialGridUtils;


public class MutableSpatialGrid extends SpatialGrid implements Mutable {

    public MutableSpatialGrid(int widthInChunks, int heightInChunks, SpatialGridUtils utils) {
        super(widthInChunks, heightInChunks, utils);
    }

    public final void put(int x, int y, byte value) {
        int chunkX = x >> CHUNK_SIZE_LOG_2;
        int chunkY = y >> CHUNK_SIZE_LOG_2;
        int chunkIndex = chunkY * widthInChunks + chunkX;
        isDirty.put(chunkIndex, DIRTY_CHUNK_FLAG);

        int cellX = (x & (CHUNK_SIZE - 1));
        int cellY = (y & (CHUNK_SIZE - 1));

        int chunkOffset = chunkIndex << FLAT_CHUNK_SIZE_LOG_2;
        int cellOffset  = (cellY << CHUNK_SIZE_LOG_2) + cellX;
        int cellIndex   = chunkOffset + cellOffset;

        chunks.put(cellIndex, value);
    }

    public final void clear() {
        utils.clear(chunks, flatSize, isDirty, flatInChunksSize, DEFAULT_DEAD_CELL_STATE);
    }

}
