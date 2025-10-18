package com.calmperson.cellularengine.domain.spatialgrid;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.cellstate.CellStateRegistry.CELL_STATES_NUMBER;

import com.calmperson.cellularengine.domain.triplebuffer.Immutable;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;


public class SpatialGrid implements Immutable {

    private static final int NW = -CHUNK_SIZE - 1;
    private static final int N  = -CHUNK_SIZE;
    private static final int NE = -CHUNK_SIZE + 1;
    private static final int W  = -1;
    private static final int C  = 0;
    private static final int E  = 1;
    private static final int SW = CHUNK_SIZE - 1;
    private static final int S  = CHUNK_SIZE;
    private static final int SE = CHUNK_SIZE + 1;

    protected final byte deadCellState;
    protected final int width;
    protected final int height;
    protected final int flatSize;
    protected final int totalWidth;
    protected final int totalHeight;
    protected final int chunkSize;
    protected final int flatChunkSize;
    protected final int chunkSizeLog2;

    protected byte[][] chunks;
    protected boolean[] isDirty;
    protected final boolean[] isStable;

    protected final int[][] statistic;

    public SpatialGrid(byte deadCellState, int width, int height, int chunkSize) {
        this.deadCellState = deadCellState;
        this.width = width;
        this.height = height;
        this.flatSize = width * height;
        this.totalWidth = width * chunkSize;
        this.totalHeight = height * chunkSize;
        this.chunkSize = chunkSize;
        this.flatChunkSize = chunkSize * chunkSize;
        this.chunkSizeLog2 = CHUNK_SIZE_LOG_2;
        this.chunks = new byte[flatSize][flatChunkSize];

        this.isDirty = new boolean[flatSize];
        this.isStable = new boolean[flatSize];

        this.statistic = new int[flatSize][CELL_STATES_NUMBER];

        Arrays.fill(isDirty, false);
        for (int i = 0; i < flatSize; i++) {
            Arrays.fill(chunks[i], deadCellState);
        }
    }

    public final void loadIntraChunkNeighborsForIndex(byte[] neighbors, int chunkIndex, int localIndex) {
        byte[] chunk = chunks[chunkIndex];

        neighbors[0] = chunk[localIndex + NW];
        neighbors[1] = chunk[localIndex + N];
        neighbors[2] = chunk[localIndex + NE];
        neighbors[3] = chunk[localIndex + W];
        neighbors[4] = chunk[localIndex + C];
        neighbors[5] = chunk[localIndex + E];
        neighbors[6] = chunk[localIndex + SW];
        neighbors[7] = chunk[localIndex + S];
        neighbors[8] = chunk[localIndex + SE];
    }

    public final void loadNeighbors(byte[] neighbors, int x, int y) {
        int mask = chunkSize - 1;

        int xm1 = x - 1, xp1 = x + 1;
        int ym1 = y - 1, yp1 = y + 1;

        int xM1Mask = xm1 & mask, xMask = x & mask, xP1Mask = xp1 & mask;
        int yM1Mask = ym1 & mask, yMask = y & mask, yP1Mask = yp1 & mask;

        int topRow    = ym1 >> chunkSizeLog2;
        int midRow    = y   >> chunkSizeLog2;
        int bottomRow = yp1 >> chunkSizeLog2;

        int leftCol   = xm1 >> chunkSizeLog2;
        int midCol    = x   >> chunkSizeLog2;
        int rightCol  = xp1 >> chunkSizeLog2;

        int tlChunk = topRow * width + leftCol;
        int tChunk  = topRow * width + midCol;
        int trChunk = topRow * width + rightCol;

        int lChunk  = midRow * width + leftCol;
        int cChunk  = midRow * width + midCol;
        int rChunk  = midRow * width + rightCol;

        int blChunk = bottomRow * width + leftCol;
        int bChunk  = bottomRow * width + midCol;
        int brChunk = bottomRow * width + rightCol;

        neighbors[0] = getCellSafe(tlChunk, yM1Mask, xM1Mask);
        neighbors[1] = getCellSafe(tChunk,  yM1Mask, xMask);
        neighbors[2] = getCellSafe(trChunk, yM1Mask, xP1Mask);

        neighbors[3] = getCellSafe(lChunk,  yMask, xM1Mask);
        neighbors[4] = getCellSafe(cChunk,  yMask, xMask);
        neighbors[5] = getCellSafe(rChunk,  yMask, xP1Mask);

        neighbors[6] = getCellSafe(blChunk, yP1Mask, xM1Mask);
        neighbors[7] = getCellSafe(bChunk,  yP1Mask, xMask);
        neighbors[8] = getCellSafe(brChunk, yP1Mask, xP1Mask);
    }

    private byte getCellSafe(int chunkIndex, int yLocal, int xLocal) {
        return (chunkIndex >= 0 && chunkIndex < flatSize) ? chunks[chunkIndex][yLocal * chunkSize + xLocal] : deadCellState;
    }

    public final byte getValueOrDefault(int x, int y) {
        int chunkX = (x >> chunkSizeLog2);
        int chunkY = (y >> chunkSizeLog2);
        if (chunkX < 0 || chunkX >= width || chunkY < 0 || chunkY >= height) return deadCellState;
        int chunkIndex = chunkY * width + chunkX;
        byte[] chunk = chunks[chunkIndex];

        int cellX = (x & (chunkSize - 1));
        int cellY = (y & (chunkSize - 1));

        return chunk[cellY * chunkSize + cellX];
    }

    public byte[] getChunk(int chunkX, int chunkY) {
        if (chunkX < 0 || chunkY < 0 || chunkX >= width || chunkY >= height) return null;
        return chunks[chunkY * width + chunkX];
    }

    public byte[] getChunk(int index) {
        if (index < 0 || index >= width * height) return null;
        return chunks[index];
    }

    public boolean isChunkDirty(int chunkX, int chunkY) {
        return isDirty[chunkY * width + chunkX];
    }

    public boolean isChunkDirty(int index) {
        return isDirty[index];
    }

    public void markChunkClean(int chunkX, int chunkY) {
        isDirty[chunkY * width + chunkX] = false;
    }

    public void markChunkClean(int index) {
        isDirty[index] = false;
    }

    public boolean isChunkStable(int chunkIndex) {
        return isStable[chunkIndex];
    }

    public boolean isChunkStable(int chunkX, int chunkY) {
        return isStable[chunkY * width + chunkX];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getTotalWidth() {
        return totalWidth;
    }

    public int getTotalHeight() {
        return totalHeight;
    }

    public int getFlatSize() {
        return flatSize;
    }

    @Override
    public void copyFrom(@NotNull Mutable mutable) {
        MutableSpatialGrid grid = (MutableSpatialGrid) mutable;
        byte[][] tempChunks = this.chunks;
        this.chunks = grid.chunks;
        grid.chunks = tempChunks;

        for (int i = 0; i < flatSize; i++) {
            this.isStable[i] = true;
            if (grid.isDirty[i]) {
                this.isStable[i] = false;
                this.isDirty[i] = true;
            }
        }

    }

    public byte getDeadCellState() {
        return deadCellState;
    }
}