package com.calmperson.cellularengine.data.spatialgrid;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import java.util.Arrays;


/**
 * This class is not thread-safe.
 */
public class MutableSpatialGrid implements SpatialGrid {

    private final short[] EMPTY_CHUNK_ARRAY;
    private final boolean[] EMPTY_STAT_ARRAY;

    private final int size;
    private final int chunkSize;
    private final int chunkSizeLog2;
    private final short[][] chunks;
    private final int offset;

    private final boolean[] isDirty;
    private final boolean[] isDead;
    private final boolean[] isStable;

    private long occupiedCellCount = 0;

    public MutableSpatialGrid(int size, int chunkSize) {
        this.size = size + 1;
        this.chunkSize = chunkSize;
        this.chunkSizeLog2 = (int) (Math.log(chunkSize) / Math.log(2));
        this.chunks = new short[this.size * this.size][chunkSize * chunkSize];
        this.offset = size / 2;

        this.isDirty = new boolean[this.size * this.size];
        this.isDead = new boolean[this.size * this.size];
        this.isStable = new boolean[this.size * this.size];

        this.EMPTY_CHUNK_ARRAY = new short[chunkSize * chunkSize];
        Arrays.fill(EMPTY_CHUNK_ARRAY, DEAD_CELL);
        this.EMPTY_STAT_ARRAY = new boolean[this.size * this.size];

        clear();
    }

    @Override
    public int countNeighbors(int globalX, int globalY) {
        int count = 0;

        int chunkX = globalX >> chunkSizeLog2;
        int chunkY = globalY >> chunkSizeLog2;

        int chunkIndex = (chunkY + offset) * size + (chunkX + offset);
        short[] chunk = chunks[chunkIndex];

        int cellX = (globalX & (chunkSize - 1));
        int cellY = (globalY & (chunkSize - 1));
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                if (x == 0 && y == 0) continue;
                int i = (cellY + y) * chunkSize + (cellX + x);
                int value = (i >= chunkSize * chunkSize || i < 0) ? getValueOrDefault(globalX, globalY, DEAD_CELL) : chunk[i];
                count += value != DEAD_CELL ? 1 : 0;
            }
        }

        return count;
    }

    @Override
    public short getValueOrDefault(int globalX, int globalY, short def) {
        int chunkX = globalX >> chunkSizeLog2;
        int chunkY = globalY >> chunkSizeLog2;

        int chunkIndex = (chunkY + offset) * size + (chunkX + offset);
        short[] chunk = chunks[chunkIndex];

        int cellIndex = (globalY & (chunkSize - 1)) * chunkSize + (globalX & (chunkSize - 1));
        short value = chunk[cellIndex];

        return value == DEAD_CELL ? def : value;
    }

    @Override
    public short[] getChunk(int chunkX, int chunkY) {
        return chunks[(chunkY + offset) * size + (chunkX + offset)];
    }

    @Override
    public boolean containsChunk(int chunkX, int chunkY) {
        return chunkX >= -offset && chunkX <= offset && chunkY >= -offset && chunkY <= offset;
    }

    @Override
    public boolean isChunkDirty(int chunkX, int chunkY) {
        return isDirty[(chunkY + offset) * size + (chunkX + offset)];
    }

    @Override
    public void markChunkClean(int chunkX, int chunkY) {
        isDirty[(chunkY + offset) * size + (chunkX + offset)] = false;
    }

    @Override
    public boolean isChunkDead(int chunkX, int chunkY) {
        return isDead[(chunkY + offset) * size + (chunkX + offset)];
    }

    @Override
    public boolean isChunkStable(int chunkX, int chunkY) {
        return isStable[(chunkY + offset) * size + (chunkX + offset)];
    }

    @Override
    public long getOccupiedCellCount() {
        return occupiedCellCount;
    }

    public void put(int globalX, int globalY, short value) {
        int chunkX = globalX >> chunkSizeLog2;
        int chunkY = globalY >> chunkSizeLog2;
        short[] chunk = chunks[(chunkY + offset) * size + (chunkX + offset)];
        chunk[(globalY & (chunkSize - 1)) * chunkSize + (globalX & (chunkSize - 1))] = value;
    }

    public void remove(int globalX, int globalY) {
        put(globalX, globalY, DEAD_CELL);
    }

    public void replace(short[][] prev, short[][] neww) {
        occupiedCellCount = 0;
        for (int i = 0; i < size * size; i++) {
            isDead[i] = true;
            isDirty[i] = false;
            isStable[i] = true;
            for (int j = 0; j < chunkSize * chunkSize; j++) {
                if (neww[i][j] != DEAD_CELL) {
                    isDead[i] = false;
                    occupiedCellCount++;
                }
                if (prev[i][j] != neww[i][j]) {
                    isDirty[i] = true;
                    isStable[i] = false;
                }
                this.chunks[i][j] = neww[i][j];
            }
        }
    }

    public void clear() {
        System.arraycopy(EMPTY_STAT_ARRAY, 0, isDead, 0, size * size);
        System.arraycopy(EMPTY_STAT_ARRAY, 0, isDirty, 0, size * size);
        System.arraycopy(EMPTY_STAT_ARRAY, 0, isStable, 0, size * size);
        for (int i = 0; i < size * size; i++) {
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
        }
        occupiedCellCount = 0;
    }

    public void copyTo(MutableSpatialGrid to) {
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                System.arraycopy(
                        getChunk(x - offset, y - offset), 0,
                        to.getChunk(x - offset, y - offset), 0,
                        chunkSize * chunkSize
                );
            }
        }
    }

    public short[][] getChunks() {
        return chunks;
    }
}
