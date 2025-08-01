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
    public long countNeighbors(int globalX, int globalY) {
        int chunkX = globalX >> chunkSizeLog2;
        int chunkY = globalY >> chunkSizeLog2;

        int chunkIndex = (chunkY + offset) * gridSize + (chunkX + offset);
        short[] chunk = chunks[chunkIndex];

        int cellX = (globalX & (chunkSize - 1));
        int cellY = (globalY & (chunkSize - 1));

        int count = 0;
        if (cellX > CHUNK_SIZE - 2 || cellX < 2 || cellY > CHUNK_SIZE - 2 || cellY < 2) {
            count += getValueOrDefault(globalX - 1, globalY + 1, DEAD_CELL) != DEAD_CELL ? 1 : 0;
            count += getValueOrDefault(globalX - 1, globalY, DEAD_CELL) != DEAD_CELL ? 1 : 0;
            count += getValueOrDefault(globalX - 1, globalY - 1, DEAD_CELL) != DEAD_CELL ? 1 : 0;
            count += getValueOrDefault(globalX, globalY + 1, DEAD_CELL) != DEAD_CELL ? 1 : 0;
            count += getValueOrDefault(globalX, globalY - 1, DEAD_CELL) != DEAD_CELL ? 1 : 0;
            count += getValueOrDefault(globalX + 1, globalY + 1, DEAD_CELL) != DEAD_CELL ? 1 : 0;
            count += getValueOrDefault(globalX + 1, globalY, DEAD_CELL) != DEAD_CELL ? 1 : 0;
            count += getValueOrDefault(globalX + 1, globalY - 1, DEAD_CELL) != DEAD_CELL ? 1 : 0;
        } else {
            count += chunk[(cellY - 1) * chunkSize + (cellX - 1)] != DEAD_CELL ? 1 : 0;
            count += chunk[(cellY - 1) * chunkSize + cellX] != DEAD_CELL ? 1 : 0;
            count += chunk[(cellY - 1) * chunkSize + (cellX + 1)] != DEAD_CELL ? 1 : 0;
            count += chunk[cellY * chunkSize + (cellX - 1)] != DEAD_CELL ? 1 : 0;
            count += chunk[cellY * chunkSize + (cellX + 1)] != DEAD_CELL ? 1 : 0;
            count += chunk[(cellY + 1) * chunkSize + (cellX - 1)] != DEAD_CELL ? 1 : 0;
            count += chunk[(cellY + 1) * chunkSize + cellX] != DEAD_CELL ? 1 : 0;
            count += chunk[(cellY + 1) * chunkSize + (cellX + 1)] != DEAD_CELL ? 1 : 0;
        }

        short state = chunk[cellY * chunkSize + cellX];
        return ((long) count << 16) | (state & 0xFFFF);
    }

    @Override
    public short getValueOrDefault(int globalX, int globalY, short def) {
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

    public void put(int globalX, int globalY, short value) {
        int chunkX = globalX >> chunkSizeLog2;
        int chunkY = globalY >> chunkSizeLog2;
        int chunkIndex = (chunkY + offset) * gridSize + (chunkX + offset);
        short[] chunk = chunks[chunkIndex];

        int cellX = (globalX & (chunkSize - 1));
        int cellY = (globalY & (chunkSize - 1));
        int cellIndex = (cellY << chunkSizeLog2) + cellX;
        chunk[(cellY << chunkSizeLog2) + cellX] = value;

        isDirty[chunkIndex] = chunk[cellIndex] != value;
    }

    public void replace(short[][] prev, short[][] next) {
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

    public void clear() {
        System.arraycopy(EMPTY_STAT_ARRAY, 0, isDead, 0, gridSize * gridSize);
        System.arraycopy(EMPTY_STAT_ARRAY, 0, isDirty, 0, gridSize * gridSize);
        System.arraycopy(EMPTY_STAT_ARRAY, 0, isStable, 0, gridSize * gridSize);
        for (int i = 0; i < gridSize * gridSize; i++) {
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
        }
        occupiedCellCount = 0;
    }

    public void copyTo(short[][] dest) {
        for (int i = 0; i < gridSize * gridSize; i++) {
            System.arraycopy(chunks[i], 0, dest[i], 0, chunkSize * chunkSize);
        }
    }

    public short[][] getChunks() {
        return chunks;
    }
}
