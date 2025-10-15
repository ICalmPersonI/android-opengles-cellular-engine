package com.calmperson.cellularengine.domain.spatialgrid;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.cellstate.CellStateRegistry.CELL_STATES_NUMBER;

import com.calmperson.cellularengine.domain.triplebuffer.Immutable;
import com.calmperson.cellularengine.domain.triplebuffer.Mutable;

import org.jetbrains.annotations.NotNull;

import java.util.Arrays;


public class SpatialGrid implements Immutable {

    protected final byte[] EMPTY_CHUNK_ARRAY;
    protected final int[] EMPTY_CHUNK_STAT_ARRAY;

    protected final byte deadCellState;
    protected final int width;
    protected final int height;
    protected final int totalWidth;
    protected final int totalHeight;
    protected final int chunkSize;
    protected final int chunkSizeLog2;
    protected final byte[][] chunks;

    private final boolean[] isDirty;
    private final boolean[] isStable;

    protected final int[][] statistic;

    public SpatialGrid(byte deadCellState, int width, int height, int chunkSize) {
        this.deadCellState = deadCellState;
        this.width = width;
        this.height = height;
        this.totalWidth = width * chunkSize;
        this.totalHeight = height * chunkSize;
        this.chunkSize = chunkSize;
        this.chunkSizeLog2 = CHUNK_SIZE_LOG_2;
        this.chunks = new byte[width * height][chunkSize * chunkSize];

        this.isDirty = new boolean[width * height];
        this.isStable = new boolean[width * height];

        this.statistic = new int[width * height][CELL_STATES_NUMBER];

        this.EMPTY_CHUNK_ARRAY = new byte[chunkSize * chunkSize];
        Arrays.fill(EMPTY_CHUNK_ARRAY, deadCellState);
        this.EMPTY_CHUNK_STAT_ARRAY = new int[CELL_STATES_NUMBER];

        clear();
    }

    public final void getNeighbors(byte[][] neighbors, int x, int y) {
        int mask  = chunkSize - 1;
        int chunkX = (x >> chunkSizeLog2);
        int chunkY = (y >> chunkSizeLog2);
        int cellX = x & mask;
        int cellY = y & mask;

        if (chunkY < 0 || chunkY >= height || chunkX < 0 || chunkX >= width) {
            return;
        }

        byte[] center = chunks[chunkY * width + chunkX];

        neighbors[1][1] = center[cellY * chunkSize + cellX];

        if (cellX > 1 && cellX < CHUNK_SIZE - 2 && cellY > 1 && cellY < CHUNK_SIZE - 2) {
            int rowUp = (cellY - 1) * chunkSize;
            int rowDown = (cellY + 1) * chunkSize;
            int rowMid = cellY * chunkSize;

            neighbors[0][0] = center[rowUp + (cellX - 1)];
            neighbors[0][1] = center[rowUp + cellX];
            neighbors[0][2] = center[rowUp + (cellX + 1)];

            neighbors[1][0] = center[rowMid + (cellX - 1)];
            neighbors[1][2] = center[rowMid + (cellX + 1)];

            neighbors[2][0] = center[rowDown + (cellX - 1)];
            neighbors[2][1] = center[rowDown + cellX];
            neighbors[2][2] = center[rowDown + (cellX + 1)];

        } else {
            int globalXm1 = x - 1;
            int globalXp1 = x + 1;
            int globalYm1 = y - 1;
            int globalYp1 = y + 1;

            int leftChunk = (globalXm1 >> chunkSizeLog2);
            int rightChunk = (globalXp1 >> chunkSizeLog2);
            int topChunk = (globalYp1 >> chunkSizeLog2);
            int bottomChunk = (globalYm1 >> chunkSizeLog2);

            int lx = globalXm1 & mask;
            int cx = x & mask;
            int rx = globalXp1 & mask;
            int ty = globalYp1 & mask;
            int cy = y & mask;
            int by = globalYm1 & mask;


            if (bottomChunk >= 0 && bottomChunk < height && leftChunk >= 0 && leftChunk < width) {
                neighbors[2][0] = chunks[bottomChunk * width + leftChunk][by * chunkSize + lx];
            }
            if (bottomChunk >= 0 && bottomChunk < height) {
                neighbors[2][1] = chunks[bottomChunk * width + chunkX][by * chunkSize + cx];
            }
            if (bottomChunk >= 0 && bottomChunk < height && rightChunk >= 0 && rightChunk < width) {
                neighbors[2][2] = chunks[bottomChunk * width + rightChunk][by * chunkSize + rx];
            }

            if (leftChunk >= 0 && leftChunk < width) {
                neighbors[1][0] = chunks[chunkY * width + leftChunk][cy * chunkSize + lx];
            }
            if (rightChunk >= 0 && rightChunk < width) {
                neighbors[1][2] = chunks[chunkY * width + rightChunk][cy * chunkSize + rx];
            }

            if (topChunk >= 0 && topChunk < height && leftChunk >= 0 && leftChunk < width) {
                neighbors[0][0] = chunks[topChunk * width + leftChunk][ty * chunkSize + lx];
            }
            if (topChunk >= 0 && topChunk < height) {
                neighbors[0][1] = chunks[topChunk * width + chunkX][ty * chunkSize + cx];
            }
            if (topChunk >= 0 && topChunk < height && rightChunk >= 0 && rightChunk < width) {
                neighbors[0][2] = chunks[topChunk * width + rightChunk][ty * chunkSize + rx];
            }
        }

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
        //if (index < 0 || index >= width * height) return false;
        return isDirty[index];
    }

    public void markChunkClean(int chunkX, int chunkY) {
        isDirty[chunkY * width + chunkX] = false;
    }

    public void markChunkClean(int index) {
        isDirty[index] = false;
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

    public final int[] summaryStatistic() {
        int[] res = new int[CELL_STATES_NUMBER];
        for (int i = 0; i < this.width * this.height; i++) {
            for (int j = 0; j < CELL_STATES_NUMBER; j++) {
                res[j] += statistic[i][j];
            }
        }
        return res;
    }

    @Override
    public void copyFrom(@NotNull Mutable mutable) {
        MutableSpatialGrid grid = (MutableSpatialGrid) mutable;
        byte[][] fromGrid = grid.getChunks();
        int[][] fromStatistic = grid.getStatistic();
        for (int i = 0; i < this.width * this.height; i++) {

            boolean isChunkDirty = grid.hasChanged(i);
            isStable[i] = !isChunkDirty;
            isDirty[i] = isChunkDirty;

            if (isChunkDirty) {
                int[] temp = this.statistic[i];
                this.statistic[i] = fromStatistic[i];
                fromStatistic[i] = temp;
            }

            byte[] temp = this.chunks[i];
            this.chunks[i] = fromGrid[i];
            fromGrid[i] = temp;

        }
    }

    private void clear() {
        Arrays.fill(isStable, false);
        Arrays.fill(isDirty, true);
        for (int i = 0; i < this.width * this.height; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
        }
    }

    protected final byte[][] getChunks() {
        return chunks;
    }
    protected final int[][] getStatistic() {
        return statistic;
    }
    public final boolean[] getIsDirtyArray() {
        return isDirty;
    }

    public byte getDeadCellState() {
        return deadCellState;
    }
}
