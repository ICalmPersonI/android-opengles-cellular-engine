package com.calmperson.cellularengine.domain.spatialgrid;

import static com.calmperson.cellularengine.Constants.CELL_STATE_NUMBER;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import java.util.Arrays;


/**
 * This class is not thread-safe.
 */
public abstract class SpatialGrid {

    protected final byte[] EMPTY_CHUNK_ARRAY;
    protected final int[] EMPTY_CHUNK_STAT_ARRAY;

    protected final int width;
    protected final int height;
    private final int totalWidth;
    private final int totalHeight;
    protected final int widthOffset;
    protected final int heighOffset;
    protected final int chunkSize;
    protected final int chunkSizeLog2;
    protected final byte[][] chunks;

    private final boolean[] isDirty;
    private final boolean[] isStable;

    protected final int[][] statistic;

    public static SpatialGrid newInstance(int width, int height, int chunkSize) {
        return new SpatialGrid(width, height, chunkSize) { };
    }

    public SpatialGrid(int width, int height, int chunkSize) {
        this.width = width + 1;
        this.height = height + 1;
        this.totalWidth = width * chunkSize;
        this.totalHeight = height * chunkSize;
        this.widthOffset = width / 2;
        this.heighOffset = height / 2;
        this.chunkSize = chunkSize;
        this.chunkSizeLog2 = CHUNK_SIZE_LOG_2;
        this.chunks = new byte[this.width * this.height][chunkSize * chunkSize];

        this.isDirty = new boolean[this.width * this.height];
        this.isStable = new boolean[this.width * this.height];

        this.statistic = new int[this.width * this.height][CELL_STATE_NUMBER];

        this.EMPTY_CHUNK_ARRAY = new byte[chunkSize * chunkSize];
        Arrays.fill(EMPTY_CHUNK_ARRAY, DEAD_CELL);
        this.EMPTY_CHUNK_STAT_ARRAY = new int[CELL_STATE_NUMBER];

        clear();
    }

    public final long getCellState(int worldX, int worldY) {
        int mask = chunkSize - 1;
        int chunkX = (worldX >> chunkSizeLog2) + widthOffset;
        int chunkY = (worldY >> chunkSizeLog2) + heighOffset;
        int cellX = worldX & mask;
        int cellY = worldY & mask;

        if (chunkY < 0 || chunkY >= height - 1 || chunkX < 0 || chunkX >= width - 1) return ((long) 0 << 16) | (0);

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
            int globalXm1 = worldX - 1;
            int globalXp1 = worldX + 1;
            int globalYm1 = worldY - 1;
            int globalYp1 = worldY + 1;

            int leftChunk = (globalXm1 >> chunkSizeLog2) + widthOffset;
            int rightChunk = (globalXp1 >> chunkSizeLog2) + widthOffset;
            int topChunk = (globalYp1 >> chunkSizeLog2) + heighOffset;
            int bottomChunk = (globalYm1 >> chunkSizeLog2) + heighOffset;

            int lx = globalXm1 & mask;
            int cx = worldX & mask;
            int rx = globalXp1 & mask;
            int ty = globalYp1 & mask;
            int cy = worldY & mask;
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


    public final byte getValueOrDefault(int worldX, int worldY, byte def) {
        int chunkX = (worldX >> chunkSizeLog2) + widthOffset;
        int chunkY = (worldY >> chunkSizeLog2) + heighOffset;
        if (chunkX < 0 || chunkX >= totalWidth || chunkY < 0 || chunkY >= totalHeight) return def;
        int chunkIndex = chunkY * width + chunkX;
        byte[] chunk = chunks[chunkIndex];

        int cellX = (worldX & (chunkSize - 1));
        int cellY = (worldY & (chunkSize - 1));
        byte value = chunk[cellY * chunkSize + cellX];

        return value == DEAD_CELL ? def : value;
    }

    public byte[] getChunk(int chunkX, int chunkY) {
        return chunks[(chunkY + heighOffset) * width + (chunkX + widthOffset)];
    }

    public boolean containsChunk(int chunkX, int chunkY) {
        return chunkX >= -widthOffset && chunkX <= widthOffset && chunkY >= -heighOffset && chunkY <= heighOffset;
    }

    public boolean isChunkDirty(int chunkX, int chunkY) {
        return isDirty[(chunkY + heighOffset) * width + (chunkX + widthOffset)];
    }

    public void markChunkClean(int chunkX, int chunkY) {
        isDirty[(chunkY + heighOffset) * width + (chunkX + widthOffset)] = false;
    }

    public boolean isChunkStable(int chunkX, int chunkY) {
        return isStable[(chunkY + heighOffset) * width + (chunkX + widthOffset)];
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
