package com.calmperson.cellularengine.domain.spatialgrid;

import com.calmperson.cellularengine.domain.triplebuffer.Immutable;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;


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

    protected final int widthInChunks;
    protected final int heightInChunks;
    protected final int flatInChunksSize;
    protected final int width;
    protected final int height;
    protected final int flatSize;

    protected byte[] chunks;
    protected boolean[] isDirty;
    protected final boolean[] isStable;

    private final byte[] chunk;

    public SpatialGrid(int widthInChunks, int heightInChunks) {
        this.widthInChunks = widthInChunks;
        this.heightInChunks = heightInChunks;
        this.flatInChunksSize = widthInChunks * heightInChunks;
        this.width = widthInChunks << CHUNK_SIZE_LOG_2;
        this.height = heightInChunks << CHUNK_SIZE_LOG_2;
        this.flatSize = width * height;

        this.chunks = new byte[flatSize];
        this.isDirty = new boolean[flatInChunksSize];
        this.isStable = new boolean[flatInChunksSize];

        this.chunk = new byte[FLAT_CHUNK_SIZE];

        Arrays.fill(isDirty, true);
        Arrays.fill(chunks, DEFAULT_DEAD_CELL_STATE);
    }

    public final byte get(int cellIndex) {
        return chunks[cellIndex];
    }

    public final byte[] getChunk(int chunkX, int chunkY) {
        if (chunkX < 0 || chunkY < 0 || chunkX >= widthInChunks || chunkY >= heightInChunks) return null;
        int chunkIndex = chunkY * widthInChunks + chunkX;
        int start = chunkIndex << FLAT_CHUNK_SIZE_LOG_2;
        System.arraycopy(chunks, start, chunk, 0, FLAT_CHUNK_SIZE);
        return chunk;
    }


    public final boolean isChunkDirty(int chunkX, int chunkY) {
        return isDirty[chunkY * widthInChunks + chunkX];
    }

    public final void markChunkClean(int chunkX, int chunkY) {
        isDirty[chunkY * widthInChunks + chunkX] = false;
    }

    public final boolean isChunkStable(int chunkIndex) {
        return isStable[chunkIndex];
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

    public final byte[] getChunks() {
        return chunks;
    }

    public final boolean[] getIsDirty() {
        return isDirty;
    }

    public final int getFlatSize() {
        return flatSize;
    }

    @Override
    public void copyFrom(@NotNull Mutable mutable) {
        MutableSpatialGrid grid = (MutableSpatialGrid) mutable;
        byte[] tempChunks = this.chunks;
        this.chunks = grid.chunks;
        grid.chunks = tempChunks;

        for (int i = 0; i < flatInChunksSize; i++) {
            this.isStable[i] = true;
            if (grid.isDirty[i]) {
                this.isStable[i] = false;
                this.isDirty[i] = true;
            }
        }

    }

}