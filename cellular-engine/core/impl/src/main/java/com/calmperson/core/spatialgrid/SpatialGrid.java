package com.calmperson.core.spatialgrid;

import static com.calmperson.api.Constants.CHUNK_SIZE_LOG2;
import static com.calmperson.core.cellstate.CellStateRegistryImpl.DEFAULT_DEAD_CELL_STATE;

import com.calmperson.api.SpatialGridChunksProvider;
import com.calmperson.spatial_grid_processor.SpatialGridUtils;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;


public abstract class SpatialGrid implements SpatialGridChunksProvider {

    public static final byte UNSTABLE_CHUNK_FLAG = 0;
    public static final byte DIRTY_CHUNK_FLAG = 1;

    protected final int widthInChunks;
    protected final int heightInChunks;
    protected final int flatInChunksSize;
    protected final int width;
    protected final int height;
    protected final int flatSize;

    protected ByteBuffer chunks;
    protected ByteBuffer isDirty;
    protected ByteBuffer isStable;

    protected final SpatialGridUtils utils;

    public SpatialGrid(int widthInChunks, int heightInChunks, SpatialGridUtils utils) {
        this.widthInChunks = widthInChunks;
        this.heightInChunks = heightInChunks;
        this.flatInChunksSize = widthInChunks * heightInChunks;
        this.width = widthInChunks << CHUNK_SIZE_LOG2;
        this.height = heightInChunks << CHUNK_SIZE_LOG2;
        this.flatSize = width * height;

        this.chunks = ByteBuffer.allocateDirect(flatSize).order(ByteOrder.nativeOrder());
        this.isDirty = ByteBuffer.allocateDirect(flatInChunksSize).order(ByteOrder.nativeOrder());
        this.isStable = ByteBuffer.allocateDirect(flatInChunksSize).order(ByteOrder.nativeOrder());

        this.utils = utils;

        for (int i = 0; i < flatInChunksSize; i++) {
            isDirty.put(i, DIRTY_CHUNK_FLAG);
        }
        for (int i = 0; i < flatSize; i++) {
            chunks.put(i, DEFAULT_DEAD_CELL_STATE);
        }
    }

    public abstract void clear();

    public int getWidthInChunks() {
        return widthInChunks;
    }

    public int getHeightInChunks() {
        return heightInChunks;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    @Override
    public ByteBuffer getChunksBuffer() {
        return chunks.asReadOnlyBuffer();
    }

    public ByteBuffer getIsDirtyBuffer() {
        return isDirty.asReadOnlyBuffer();
    }

    public ByteBuffer getIsStableBuffer() {
        return isStable.asReadOnlyBuffer();
    }

    public void dispose() {
        this.chunks = null;
        this.isDirty = null;
        this.isStable = null;
    }

}