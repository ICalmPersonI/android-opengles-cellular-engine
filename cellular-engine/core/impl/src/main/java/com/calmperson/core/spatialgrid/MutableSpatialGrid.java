package com.calmperson.core.spatialgrid;

import static com.calmperson.api.Constants.CHUNK_SIZE;
import static com.calmperson.api.Constants.CHUNK_SIZE_LOG2;
import static com.calmperson.api.Constants.FLAT_CHUNK_SIZE;
import static com.calmperson.api.Constants.FLAT_CHUNK_SIZE_LOG2;
import static com.calmperson.core.cellstate.CellStateRegistryImpl.DEFAULT_DEAD_CELL_STATE;

import com.calmperson.spatial_grid_processor.SpatialGridUtils;

import org.tinylog.Logger;

import java.nio.ByteBuffer;


public class MutableSpatialGrid extends SpatialGridImpl {

    public MutableSpatialGrid(int widthInChunks, int heightInChunks, SpatialGridUtils utils) {
        super(widthInChunks, heightInChunks, utils);
    }

    public void put(int x, int y, byte value) {
        int chunkX = x >> CHUNK_SIZE_LOG2;
        int chunkY = y >> CHUNK_SIZE_LOG2;
        if (chunkX < 0 || chunkX >= widthInChunks || chunkY < 0 || chunkY >= heightInChunks) {
            Logger.error(() -> "Coordinates (x=" + x + ", y=" + y + " are out of bounds.");
            return;
        }

        int chunkIndex = chunkY * widthInChunks + chunkX;
        isDirty.put(chunkIndex, DIRTY_CHUNK_FLAG);

        int cellX = (x & (CHUNK_SIZE - 1));
        int cellY = (y & (CHUNK_SIZE - 1));

        int chunkOffset = chunkIndex << FLAT_CHUNK_SIZE_LOG2;
        int cellOffset  = (cellY << CHUNK_SIZE_LOG2) + cellX;
        int cellIndex   = chunkOffset + cellOffset;

        chunks.put(cellIndex, value);
    }

    public void put(int chunkX, int chunkY, ByteBuffer buffer) {
        if (chunkX < 0 || chunkX >= widthInChunks || chunkY < 0 || chunkY >= heightInChunks) {
            Logger.error(() -> "Coordinates (chunkX=" + chunkX + ", chunkY=" + chunkY + " are out of bounds.");
            return;
        }

        if (buffer.capacity() != FLAT_CHUNK_SIZE) {
            Logger.error(() -> "Buffer capacity (" + buffer.capacity() + ") should be equal to flat chunk size (" + FLAT_CHUNK_SIZE + ").");
            return;
        }

        int chunkIndex = chunkY * widthInChunks + chunkX;
        isDirty.put(chunkIndex, DIRTY_CHUNK_FLAG);
        isStable.put(chunkIndex, UNSTABLE_CHUNK_FLAG);

        int chunkOffset = chunkIndex << FLAT_CHUNK_SIZE_LOG2;
        utils.put(chunkOffset, buffer, chunks);
    }

    public void replaceWith(SpatialGridImpl src) {
        utils.copy(
                src.chunks, this.chunks, flatSize,
                src.isDirty, this.isDirty,
                src.isStable, this.isStable,
                flatInChunksSize
        );
    }

    public void merge(MutableSpatialGrid src) {
        ByteBuffer temp = this.chunks;
        this.chunks = src.chunks;
        src.chunks = temp;

        utils.mergeBufferState(
                this.isDirty, this.isStable,
                src.isDirty, src.isStable,
                flatInChunksSize
        );
    }

    @Override
    public void clear() {
        utils.clear(chunks, flatSize, isDirty, flatInChunksSize, DEFAULT_DEAD_CELL_STATE);
    }

}
