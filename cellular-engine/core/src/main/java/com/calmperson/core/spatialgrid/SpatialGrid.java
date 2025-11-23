package com.calmperson.core.spatialgrid;

import com.calmperson.core.triplebuffer.Immutable;
import com.calmperson.core.triplebuffer.Mutable;
import com.calmperson.spatial_grid_processor.SpatialGridUtils;

import org.jetbrains.annotations.NotNull;

import java.nio.ByteBuffer;


public class SpatialGrid implements Immutable {

    public final static int CHUNK_SIZE = 256;
    public final static int CHUNK_SIZE_LOG_2 = (int) (Math.log(CHUNK_SIZE) / Math.log(2));
    public final static int FLAT_CHUNK_SIZE = CHUNK_SIZE * CHUNK_SIZE;
    public final static int FLAT_CHUNK_SIZE_LOG_2 = (int) (Math.log(FLAT_CHUNK_SIZE) / Math.log(2));

    public final static int MIN_CHUNKS_X = (int) Math.ceil(Integer.MIN_VALUE / (double) CHUNK_SIZE);
    public final static int MAX_CHUNKS_X = (int) Math.ceil(Integer.MAX_VALUE / (double) CHUNK_SIZE);
    public final static int MIN_CHUNKS_Y = (int) Math.ceil(Integer.MIN_VALUE / (double) CHUNK_SIZE);
    public final static int MAX_CHUNKS_Y = (int) Math.ceil(Integer.MAX_VALUE / (double) CHUNK_SIZE);

    public static final byte DEFAULT_DEAD_CELL_STATE = 0;
    public static final byte CLEAN_CHUNK_FLAG = 0;
    public static final byte DIRTY_CHUNK_FLAG = 1;

    protected final int widthInChunks;
    protected final int heightInChunks;
    protected final int flatInChunksSize;
    protected final int width;
    protected final int height;
    protected final int flatSize;

    protected ByteBuffer chunks;
    protected ByteBuffer isDirty;
    protected final ByteBuffer isStable;

    protected SpatialGridUtils utils;

    public SpatialGrid(int widthInChunks, int heightInChunks, SpatialGridUtils utils) {
        this.widthInChunks = widthInChunks;
        this.heightInChunks = heightInChunks;
        this.flatInChunksSize = widthInChunks * heightInChunks;
        this.width = widthInChunks << CHUNK_SIZE_LOG_2;
        this.height = heightInChunks << CHUNK_SIZE_LOG_2;
        this.flatSize = width * height;

        this.chunks = ByteBuffer.allocateDirect(flatSize);
        this.isDirty = ByteBuffer.allocateDirect(flatInChunksSize);
        this.isStable = ByteBuffer.allocateDirect(flatInChunksSize);

        this.utils = utils;

        for (int i = 0; i < flatInChunksSize; i++) {
            isDirty.put(i, DIRTY_CHUNK_FLAG);
        }
        for (int i = 0; i < flatSize; i++) {
            chunks.put(i, DEFAULT_DEAD_CELL_STATE);
        }
    }

    public final boolean isChunkDirty(int chunkX, int chunkY) {
        return isDirty.get(chunkY * widthInChunks + chunkX) == DIRTY_CHUNK_FLAG;
    }

    public final void markChunkClean(int chunkX, int chunkY) {
        isDirty.put(chunkY * widthInChunks + chunkX, CLEAN_CHUNK_FLAG);
    }

    public final int getWidthInChunks() {
        return widthInChunks;
    }

    public final int getHeightInChunks() {
        return heightInChunks;
    }

    public final int getWidth() {
        return width;
    }

    public final int getHeight() {
        return height;
    }

    public final ByteBuffer getChunksArr() {
        return chunks;
    }

    public final ByteBuffer getIsDirtyArr() {
        return isDirty;
    }

    public ByteBuffer getIsStableArr() {
        return isStable;
    }

    @Override
    public void copyFrom(@NotNull Mutable mutable) {
        MutableSpatialGrid grid = (MutableSpatialGrid) mutable;


        ByteBuffer temp = this.chunks;
        this.chunks = grid.chunks;
        grid.chunks = temp;

        utils.mergeBufferState(
                this.isDirty, this.isStable,
                grid.isDirty, grid.isStable,
                flatInChunksSize
        );

    }

}