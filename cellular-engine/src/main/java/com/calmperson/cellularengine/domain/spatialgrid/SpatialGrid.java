package com.calmperson.cellularengine.domain.spatialgrid;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;

import com.calmperson.cellularengine.domain.triplebuffer.Immutable;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;


public class SpatialGrid implements Immutable {

    protected static final byte[] EMPTY_CHUNK_ARRAY = new byte[CHUNK_SIZE * CHUNK_SIZE];

    protected final byte deadCellState;
    protected final int widthInChunks;
    protected final int heightInChunks;
    protected final int flatInChunksSize;
    protected final int totalWidth;
    protected final int totalHeight;
    protected final int chunkSize;
    protected final int flatChunkSize;
    protected final int chunkSizeLog2;

    protected byte[][] chunks;
    protected boolean[] isDirty;
    protected final boolean[] isStable;

    public SpatialGrid(byte deadCellState, int widthInChunks, int heightInChunks, int chunkSize) {
        this.deadCellState = deadCellState;
        this.widthInChunks = widthInChunks;
        this.heightInChunks = heightInChunks;
        this.flatInChunksSize = widthInChunks * heightInChunks;
        this.totalWidth = widthInChunks * chunkSize;
        this.totalHeight = heightInChunks * chunkSize;
        this.chunkSize = chunkSize;
        this.flatChunkSize = chunkSize * chunkSize;
        this.chunkSizeLog2 = CHUNK_SIZE_LOG_2;
        this.chunks = new byte[flatInChunksSize][flatChunkSize];

        this.isDirty = new boolean[flatInChunksSize];
        this.isStable = new boolean[flatInChunksSize];

        Arrays.fill(EMPTY_CHUNK_ARRAY, deadCellState);
        Arrays.fill(isDirty, false);
        for (int i = 0; i < flatInChunksSize; i++) {
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, flatChunkSize);
        }
    }

    public final byte getValue(int chunkIndex, int yLocal, int xLocal) {
        return (chunkIndex >= 0 && chunkIndex < flatInChunksSize) ? chunks[chunkIndex][yLocal * chunkSize + xLocal] : deadCellState;
    }

    public final byte getValueOrDefault(int x, int y, byte def) {
        int chunkX = (x >> chunkSizeLog2);
        int chunkY = (y >> chunkSizeLog2);
        int chunkIndex = chunkY * widthInChunks + chunkX;
        if (chunkX < 0 || chunkX >= widthInChunks || chunkY < 0 || chunkY >= heightInChunks) return def;
        byte[] chunk = chunks[chunkIndex];

        int cellX = (x & (chunkSize - 1));
        int cellY = (y & (chunkSize - 1));

        return chunk[cellY * chunkSize + cellX];
    }

    public final byte[] getChunk(int chunkX, int chunkY) {
        if (chunkX < 0 || chunkY < 0 || chunkX >= widthInChunks || chunkY >= heightInChunks) return null;
        return chunks[chunkY * widthInChunks + chunkX];
    }

    public final byte[] getChunk(int index) {
        if (index < 0 || index >= widthInChunks * heightInChunks) return null;
        return chunks[index];
    }

    public final boolean isChunkDirty(int chunkX, int chunkY) {
        return isDirty[chunkY * widthInChunks + chunkX];
    }

    public final boolean isChunkDirty(int index) {
        return isDirty[index];
    }

    public final void markChunkClean(int chunkX, int chunkY) {
        isDirty[chunkY * widthInChunks + chunkX] = false;
    }

    public final void markChunkClean(int index) {
        isDirty[index] = false;
    }

    public final boolean isChunkStable(int chunkIndex) {
        return isStable[chunkIndex];
    }

    public final boolean isChunkStable(int chunkX, int chunkY) {
        return isStable[chunkY * widthInChunks + chunkX];
    }

    public final int getWidthInChunks() {
        return widthInChunks;
    }

    public final int getHeightInChunks() {
        return heightInChunks;
    }

    public final int getTotalWidth() {
        return totalWidth;
    }

    public final int getTotalHeight() {
        return totalHeight;
    }

    public final int getFlatInChunksSize() {
        return flatInChunksSize;
    }

    public final int getChunkSizeLog2() {
        return chunkSizeLog2;
    }

    public final byte getDeadCellState() {
        return deadCellState;
    }

    @Override
    public void copyFrom(@NotNull Mutable mutable) {
        MutableSpatialGrid grid = (MutableSpatialGrid) mutable;
        byte[][] tempChunks = this.chunks;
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