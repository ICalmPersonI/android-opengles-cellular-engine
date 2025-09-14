package com.calmperson.cellularengine.domain.spatialgrid;

import static com.calmperson.cellularengine.Constants.CELL_STATE_NUMBER;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import java.util.Arrays;


public abstract class SpatialGrid {

    protected final byte[] EMPTY_CHUNK_ARRAY;
    protected final int[] EMPTY_CHUNK_STAT_ARRAY;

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

    public SpatialGrid(int width, int height, int chunkSize) {
        this.width = width;
        this.height = height;
        this.totalWidth = width * chunkSize;
        this.totalHeight = height * chunkSize;
        this.chunkSize = chunkSize;
        this.chunkSizeLog2 = CHUNK_SIZE_LOG_2;
        this.chunks = new byte[width * height][chunkSize * chunkSize];

        this.isDirty = new boolean[width * height];
        this.isStable = new boolean[width * height];

        this.statistic = new int[width * height][CELL_STATE_NUMBER];

        this.EMPTY_CHUNK_ARRAY = new byte[chunkSize * chunkSize];
        Arrays.fill(EMPTY_CHUNK_ARRAY, DEAD_CELL);
        this.EMPTY_CHUNK_STAT_ARRAY = new int[CELL_STATE_NUMBER];

        clear();
    }

    public final long getCellState(int x, int y) {
        int mask  = chunkSize - 1;
        int chunkX = (x >> chunkSizeLog2);
        int chunkY = (y >> chunkSizeLog2);
        int cellX = x & mask;
        int cellY = y & mask;

        if (chunkY < 0 || chunkY >= height || chunkX < 0 || chunkX >= width) return ((long) 0 << 16) | (0);

        byte[] center = chunks[chunkY * width + chunkX];

        byte state = center[cellY * chunkSize + cellX];

        int count = 0;
        if (cellX > 1 && cellX < CHUNK_SIZE - 2 && cellY > 1 && cellY < CHUNK_SIZE - 2) {
            int rowUp = (cellY - 1) * chunkSize;
            int rowDown = (cellY + 1) * chunkSize;
            int rowMid = cellY * chunkSize;

            count += center[rowUp + (cellX - 1)] != DEAD_CELL ? 1 : 0;
            count += center[rowUp + cellX] != DEAD_CELL ? 1 : 0;
            count += center[rowUp + (cellX + 1)] != DEAD_CELL ? 1 : 0;

            count += center[rowMid + (cellX - 1)] != DEAD_CELL ? 1 : 0;
            count += center[rowMid + (cellX + 1)] != DEAD_CELL ? 1 : 0;

            count += center[rowDown + (cellX - 1)] != DEAD_CELL ? 1 : 0;
            count += center[rowDown + cellX] != DEAD_CELL ? 1 : 0;
            count += center[rowDown + (cellX + 1)] != DEAD_CELL ? 1 : 0;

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
                count += chunks[bottomChunk * width + leftChunk][by * chunkSize + lx] != DEAD_CELL ? 1 : 0;
            }
            if (bottomChunk >= 0 && bottomChunk < height) {
                count += chunks[bottomChunk * width + chunkX][by * chunkSize + cx] != DEAD_CELL ? 1 : 0;
            }
            if (bottomChunk >= 0 && bottomChunk < height && rightChunk >= 0 && rightChunk < width) {
                count += chunks[bottomChunk * width + rightChunk][by * chunkSize + rx] != DEAD_CELL ? 1 : 0;
            }

            if (leftChunk >= 0 && leftChunk < width) {
                count += chunks[chunkY * width + leftChunk][cy * chunkSize + lx] != DEAD_CELL ? 1 : 0;
            }
            if (rightChunk >= 0 && rightChunk < width) {
                count += chunks[chunkY * width + rightChunk][cy * chunkSize + rx] != DEAD_CELL ? 1 : 0;
            }

            if (topChunk >= 0 && topChunk < height && leftChunk >= 0 && leftChunk < width) {
                count += chunks[topChunk * width + leftChunk][ty * chunkSize + lx] != DEAD_CELL ? 1 : 0;
            }
            if (topChunk >= 0 && topChunk < height) {
                count += chunks[topChunk * width + chunkX][ty * chunkSize + cx] != DEAD_CELL ? 1 : 0;
            }
            if (topChunk >= 0 && topChunk < height && rightChunk >= 0 && rightChunk < width) {
                count += chunks[topChunk * width + rightChunk][ty * chunkSize + rx] != DEAD_CELL ? 1 : 0;
            }
        }

        return ((long) count << 16) | (state & 0xFF);
    }


    public final byte getValueOrDefault(int x, int y, byte def) {
        int chunkX = (x >> chunkSizeLog2);
        int chunkY = (y >> chunkSizeLog2);
        if (chunkX < 0 || chunkX >= width || chunkY < 0 || chunkY >= height) return def;
        int chunkIndex = chunkY * width + chunkX;
        byte[] chunk = chunks[chunkIndex];

        int cellX = (x & (chunkSize - 1));
        int cellY = (y & (chunkSize - 1));
        byte value = chunk[cellY * chunkSize + cellX];

        return value == DEAD_CELL ? def : value;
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
        if (index < 0 || index >= width * height) return false;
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
        int[] res = new int[CELL_STATE_NUMBER];
        for (int i = 0; i < this.width * this.height; i++) {
            for (int j = 0; j < CELL_STATE_NUMBER; j++) {
                res[j] += statistic[i][j];
            }
        }
        return res;
    }

    public final void replace(MutableSpatialGrid replaceFrom) {
        byte[][] fromGrid = replaceFrom.getChunks();
        int[][] fromStatistic = replaceFrom.getStatistic();
        for (int i = 0; i < this.width * this.height; i++) {

            boolean isChunkDirty = replaceFrom.hasChanged(i);
            isStable[i] = !isChunkDirty;
            if (!isDirty[i]) {
                isDirty[i] = isChunkDirty;
            }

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

    public final void copy(SpatialGrid copyFrom) {
        byte[][] fromGrid = copyFrom.getChunks();
        int[][] fromStatistic = copyFrom.getStatistic();
        boolean[] formIsDirty = copyFrom.getIsDirtyArray();
        for (int i = 0; i < this.width * this.height; i++) {

            boolean isChunkDirty = formIsDirty[i];
            isStable[i] = !isChunkDirty;
            if (!isDirty[i]) {
                isDirty[i] = isChunkDirty;
            }

            if (isChunkDirty) {
                System.arraycopy(fromStatistic[i], 0, this.statistic[i], 0, statistic[i].length);
            }
            System.arraycopy(fromGrid[i], 0, chunks[i], 0, chunkSize * chunkSize);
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

}
