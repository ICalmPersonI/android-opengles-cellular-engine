package com.calmperson.cellularengine.data.spatialgrid;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import java.util.Arrays;


/**
 * This class is not thread-safe.
 */
public class MutableSpatialGrid implements SpatialGrid {

    private final short[] EMPTY_CHUNK_ARRAY;
    private final boolean[] EMPTY_STAT_ARRAY;

    private final int gridSize;
    private final int offset;
    private final int chunkSize;
    private final int chunkSizeLog2;
    private final short[][] chunks;

    private final boolean[] isDirty;
    private final boolean[] isDead;
    private final boolean[] isStable;

    private long occupiedCellCount = 0;

    public MutableSpatialGrid(int gridSize, int chunkSize) {
        this.gridSize = gridSize + 1;
        this.offset = gridSize / 2;
        this.chunkSize = chunkSize;
        this.chunkSizeLog2 = (int) (Math.log(chunkSize) / Math.log(2));
        this.chunks = new short[this.gridSize * this.gridSize][chunkSize * chunkSize];

        this.isDirty = new boolean[this.gridSize * this.gridSize];
        this.isDead = new boolean[this.gridSize * this.gridSize];
        this.isStable = new boolean[this.gridSize * this.gridSize];

        this.EMPTY_CHUNK_ARRAY = new short[chunkSize * chunkSize];
        Arrays.fill(EMPTY_CHUNK_ARRAY, DEAD_CELL);
        this.EMPTY_STAT_ARRAY = new boolean[this.gridSize * this.gridSize];

        clear();
    }

    @Override
    public final long getCellState(int globalX, int globalY) {
         int mask = chunkSize - 1;
         int chunkX = (globalX >> chunkSizeLog2) + offset;
         int chunkY = (globalY >> chunkSizeLog2) + offset;
         int cellX = globalX & mask;
         int cellY = globalY & mask;

         short[] center = chunks[chunkY * gridSize + chunkX];

         short state = center[cellY * chunkSize + cellX];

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
             int globalXm1 = globalX - 1;
             int globalXp1 = globalX + 1;
             int globalYm1 = globalY - 1;
             int globalYp1 = globalY + 1;

             int leftChunk = (globalXm1 >> chunkSizeLog2) + offset;
             int rightChunk = (globalXp1 >> chunkSizeLog2) + offset;
             int topChunk = (globalYp1 >> chunkSizeLog2) + offset;
             int bottomChunk = (globalYm1 >> chunkSizeLog2) + offset;

             int lx = globalXm1 & mask;
             int cx = globalX & mask;
             int rx = globalXp1 & mask;
             int ty = globalYp1 & mask;
             int cy = globalY & mask;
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

        return ((long) count << 16) | (state & 0xFFFF);
    }

    @Override
    public final short getValueOrDefault(int globalX, int globalY, short def) {
        int chunkX = globalX >> chunkSizeLog2;
        int chunkY = globalY >> chunkSizeLog2;
        short[] chunk = chunks[(chunkY + offset) * gridSize + (chunkX + offset)];

        int cellX = (globalX & (chunkSize - 1));
        int cellY = (globalY & (chunkSize - 1));
        short value = chunk[cellY * chunkSize + cellX];

        return value == DEAD_CELL ? def : value;
    }

    @Override
    public short[] getChunk(int chunkX, int chunkY) {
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
    public boolean isChunkDead(int chunkX, int chunkY) {
        return isDead[(chunkY + offset) * gridSize + (chunkX + offset)];
    }

    @Override
    public boolean isChunkStable(int chunkX, int chunkY) {
        return isStable[(chunkY + offset) * gridSize + (chunkX + offset)];
    }

    @Override
    public long getOccupiedCellCount() {
        return occupiedCellCount;
    }

    public final void put(int globalX, int globalY, short value) {
        int chunkX = globalX >> chunkSizeLog2;
        int chunkY = globalY >> chunkSizeLog2;
        int chunkIndex = (chunkY + offset) * gridSize + (chunkX + offset);
        short[] chunk = chunks[chunkIndex];

        int cellX = (globalX & (chunkSize - 1));
        int cellY = (globalY & (chunkSize - 1));
        int cellIndex = (cellY << chunkSizeLog2) + cellX;
        chunk[(cellY << chunkSizeLog2) + cellX] = value;

        isDirty[chunkIndex] = !isDirty[chunkIndex] && chunk[cellIndex] != value;
    }

    public final void replace(short[][] prev, short[][] next) {
        occupiedCellCount = 0;
        for (int i = 0; i < gridSize * gridSize; i++) {

            isDead[i] = true;
            isDirty[i] = false;
            isStable[i] = true;

            int size = chunkSize * chunkSize;
            for (int j = 0; j < size / 2; j++) {
                int left = j;
                int right = size - j - 1;

                if (next[i][left] != DEAD_CELL) {
                    isDead[i] = false;
                    occupiedCellCount++;
                }
                if (prev[i][left] != next[i][left]) {
                    isDirty[i] = true;
                    isStable[i] = false;
                }
                this.chunks[i][left] = next[i][left];


                if (next[i][right] != DEAD_CELL) {
                    isDead[i] = false;
                    occupiedCellCount++;
                }
                if (prev[i][right] != next[i][right]) {
                    isDirty[i] = true;
                    isStable[i] = false;
                }
                this.chunks[i][right] = next[i][right];
            }
        }
    }

    public final void clear() {
        System.arraycopy(EMPTY_STAT_ARRAY, 0, isDead, 0, gridSize * gridSize);
        System.arraycopy(EMPTY_STAT_ARRAY, 0, isDirty, 0, gridSize * gridSize);
        System.arraycopy(EMPTY_STAT_ARRAY, 0, isStable, 0, gridSize * gridSize);
        for (int i = 0; i < gridSize * gridSize; i++) {
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
        }
        occupiedCellCount = 0;
    }

    public final void copyTo(short[][] dest) {
        for (int i = 0; i < gridSize * gridSize; i++) {
            System.arraycopy(chunks[i], 0, dest[i], 0, chunkSize * chunkSize);
        }
    }

    public final short[][] getChunks() {
        return chunks;
    }

}
