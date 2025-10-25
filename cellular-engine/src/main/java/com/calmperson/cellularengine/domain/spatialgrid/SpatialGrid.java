package com.calmperson.cellularengine.domain.spatialgrid;

import com.calmperson.cellularengine.domain.triplebuffer.Immutable;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;


public class SpatialGrid implements Immutable {

    protected final byte deadCellState;
    protected final int widthInChunks;
    protected final int heightInChunks;
    protected final int flatInChunksSize;
    protected final int width;
    protected final int height;
    protected final int flatSize;
    protected final int chunkSize;
    protected final int flatChunkSize;
    protected final int chunkSizeLog2;

    protected byte[] chunks;
    protected boolean[] isDirty;
    protected final boolean[] isStable;

    private final byte[] chunk;

    public SpatialGrid(byte deadCellState, int widthInChunks, int heightInChunks, int chunkSize) {
        this.deadCellState = deadCellState;
        this.widthInChunks = widthInChunks;
        this.heightInChunks = heightInChunks;
        this.flatInChunksSize = widthInChunks * heightInChunks;
        this.width = widthInChunks * chunkSize;
        this.height = heightInChunks * chunkSize;
        this.flatSize = width * height;
        this.chunkSize = chunkSize;
        this.flatChunkSize = chunkSize * chunkSize;
        this.chunkSizeLog2 = (int) (Math.log(chunkSize) / Math.log(2));

        this.chunks = new byte[flatSize];
        this.isDirty = new boolean[flatInChunksSize];
        this.isStable = new boolean[flatInChunksSize];

        this.chunk = new byte[chunkSize * chunkSize];

        Arrays.fill(isDirty, true);
        Arrays.fill(chunks, deadCellState);
    }

    public final byte get(int cellIndex) {
        return chunks[cellIndex];
    }

    public final byte[] getChunk(int chunkX, int chunkY) {
        if (chunkX < 0 || chunkY < 0 || chunkX >= widthInChunks || chunkY >= heightInChunks) return null;
        int chunkIndex = chunkY * widthInChunks + chunkX;
        int start = chunkIndex * flatChunkSize;
        System.arraycopy(chunks, start, chunk, 0, flatChunkSize);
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


    public final byte getDeadCellState() {
        return deadCellState;
    }

    public final byte[] getChunks() {
        return chunks;
    }

    public final boolean[] getIsDirty() {
        return isDirty;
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