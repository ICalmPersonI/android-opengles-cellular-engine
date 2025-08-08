package com.calmperson.cellularengine.data.spatialgrid;

import static com.calmperson.cellularengine.Constants.CELL_STATE_NUMBER;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE;

import com.calmperson.cellularengine.engine.core.UpdateBuffer;

import java.util.Arrays;


/**
 * This class is not thread-safe.
 */
public class MutableSpatialGrid implements SpatialGrid {
    private final byte[] EMPTY_CHUNK_ARRAY;
    private final int[] EMPTY_CHUNK_STAT_ARRAY;

    private final int gridSize;
    private final int offset;
    private final int chunkSize;
    private final int chunkSizeLog2;
    private final byte[][] chunks;

    private final boolean[] isDirty;
    private final boolean[] isStable;

    private final int[][] statistic;

    public MutableSpatialGrid(int gridSize, int chunkSize) {
        this.gridSize = gridSize + 1;
        this.offset = gridSize / 2;
        this.chunkSize = chunkSize;
        this.chunkSizeLog2 = CHUNK_SIZE_LOG_2;
        this.chunks = new byte[this.gridSize * this.gridSize][chunkSize * chunkSize];

        this.isDirty = new boolean[this.gridSize * this.gridSize];
        this.isStable = new boolean[this.gridSize * this.gridSize];

        this.statistic = new int[this.gridSize * this.gridSize][CELL_STATE_NUMBER];

        this.EMPTY_CHUNK_ARRAY = new byte[chunkSize * chunkSize];
        Arrays.fill(EMPTY_CHUNK_ARRAY, DEAD_CELL);
        this.EMPTY_CHUNK_STAT_ARRAY = new int[CELL_STATE_NUMBER];

        clear();
    }

    @Override
    public final long getCellState(int worldX, int worldY) {
         int mask = chunkSize - 1;
         int chunkX = (worldX >> chunkSizeLog2) + offset;
         int chunkY = (worldY >> chunkSizeLog2) + offset;
         int cellX = worldX & mask;
         int cellY = worldY & mask;

         byte[] center = chunks[chunkY * gridSize + chunkX];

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

             int leftChunk = (globalXm1 >> chunkSizeLog2) + offset;
             int rightChunk = (globalXp1 >> chunkSizeLog2) + offset;
             int topChunk = (globalYp1 >> chunkSizeLog2) + offset;
             int bottomChunk = (globalYm1 >> chunkSizeLog2) + offset;

             int lx = globalXm1 & mask;
             int cx = worldX & mask;
             int rx = globalXp1 & mask;
             int ty = globalYp1 & mask;
             int cy = worldY & mask;
             int by = globalYm1 & mask;

            count += chunks[bottomChunk * gridSize + leftChunk][by * chunkSize + lx] != DEAD_CELL ? 1 : 0;
            count += chunks[bottomChunk * gridSize + chunkX][by * chunkSize + cx] != DEAD_CELL ? 1 : 0;
            count += chunks[bottomChunk * gridSize + rightChunk][by * chunkSize + rx] != DEAD_CELL ? 1 : 0;

            count += chunks[chunkY * gridSize + leftChunk][cy * chunkSize + lx] != DEAD_CELL ? 1 : 0;
            count += chunks[chunkY * gridSize + rightChunk][cy * chunkSize + rx] != DEAD_CELL ? 1 : 0;

            count += chunks[topChunk * gridSize + leftChunk][ty * chunkSize + lx] != DEAD_CELL ? 1 : 0;
            count += chunks[topChunk * gridSize + chunkX][ty * chunkSize + cx] != DEAD_CELL ? 1 : 0;
            count += chunks[topChunk * gridSize + rightChunk][ty * chunkSize + rx] != DEAD_CELL ? 1 : 0;
        }

        return ((long) count << 16) | (state & 0xFF);
    }

    @Override
    public final byte getValueOrDefault(int worldX, int worldY, byte def) {
        int chunkX = (worldX >> chunkSizeLog2) + offset;
        int chunkY = (worldY >> chunkSizeLog2) + offset;
        if (chunkX < 0 || chunkX >= SPATIAL_GRID_SIZE || chunkY < 0 || chunkY >= SPATIAL_GRID_SIZE) return def;
        int chunkIndex = chunkY * gridSize + chunkX;
        byte[] chunk = chunks[chunkIndex];

        int cellX = (worldX & (chunkSize - 1));
        int cellY = (worldY & (chunkSize - 1));
        byte value = chunk[cellY * chunkSize + cellX];

        return value == DEAD_CELL ? def : value;
    }

    @Override
    public byte[] getChunk(int chunkX, int chunkY) {
        return chunks[(chunkY + offset) * gridSize + (chunkX + offset)];
    }

    @Override
    public boolean containsChunk(int chunkX, int chunkY) {
        return chunkX >= -offset && chunkX <= offset && chunkY >= -offset && chunkY <= offset;
    }

    @Override
    public boolean isChunkDirty(int chunkX, int chunkY) {
        return isDirty[(chunkY + offset) * gridSize + (chunkX + offset)];
    }

    @Override
    public void markChunkClean(int chunkX, int chunkY) {
        isDirty[(chunkY + offset) * gridSize + (chunkX + offset)] = false;
    }

    @Override
    public boolean isChunkStable(int chunkX, int chunkY) {
        return isStable[(chunkY + offset) * gridSize + (chunkX + offset)];
    }

    @Override
    public final int[] summaryStatistic() {
        int[] res = new int[CELL_STATE_NUMBER];
        for (int i = 0; i < gridSize * gridSize; i++) {
            for (int j = 0; j < CELL_STATE_NUMBER; j++) {
                res[j] += statistic[i][j];
            }
        }
        return res;
    }

    public final void replace(UpdateBuffer nextBuffer) {
        byte[][] next = nextBuffer.getChunks();
        int[][] nextStat = nextBuffer.getStatistic();
        for (int i = 0; i < gridSize * gridSize; i++) {

            boolean isNextChunkDirty = nextBuffer.isDirty(i);
            isStable[i] = !isNextChunkDirty;
            if (!isDirty[i]) {
                isDirty[i] = isNextChunkDirty;
            }

            if (isNextChunkDirty) {
                int[] temp = this.statistic[i];
                this.statistic[i] = nextStat[i];
                nextStat[i] = temp;
            }

            byte[] temp = this.chunks[i];
            this.chunks[i] = next[i];
            next[i] = temp;

        }
    }

    public final void copy(UpdateBuffer nextBuffer) {
        byte[][] next = nextBuffer.getChunks();
        int[][] nextStat = nextBuffer.getStatistic();
        for (int i = 0; i < gridSize * gridSize; i++) {

            boolean isNextChunkDirty = nextBuffer.isDirty(i);
            isStable[i] = !isNextChunkDirty;
            if (!isDirty[i]) {
                isDirty[i] = isNextChunkDirty;
            }

            if (isNextChunkDirty) {
                int[] temp = this.statistic[i];
                this.statistic[i] = nextStat[i];
                nextStat[i] = temp;
            }
            System.arraycopy(next[i], 0, chunks[i], 0, chunkSize * chunkSize);

        }
    }

    public final void clear() {
        Arrays.fill(isStable, false);
        Arrays.fill(isDirty, true);
        for (int i = 0; i < gridSize * gridSize; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
        }
    }

    public final byte[][] getChunks() {
        return chunks;
    }

    public int[][] getStatistic() {
        return statistic;
    }
}
