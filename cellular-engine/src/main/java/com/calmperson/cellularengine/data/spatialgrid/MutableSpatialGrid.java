package com.calmperson.cellularengine.data.spatialgrid;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;

import java.util.Arrays;


/**
 * This class is not thread-safe.
 */
public class MutableSpatialGrid implements SpatialGrid {

    private final int size;
    private final int chunkSize;
    private final short[][][] chunks;
    private final int offset;

    private final boolean[][] isDirty;
    private final boolean[][] isDead;
    private final boolean[][] isStable;

    private long occupiedCellCount = 0;

    public MutableSpatialGrid(int size, int chunkSize) {
        this.size = size + 1;
        this.chunkSize = chunkSize;
        this.chunks = new short[this.size][this.size][chunkSize * chunkSize];
        this.offset = size / 2;

        this.isDirty = new boolean[this.size][this.size];
        this.isDead = new boolean[this.size][this.size];
        this.isStable = new boolean[this.size][this.size];
        clear();
    }

    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();


    @Override
    public short getValue(int globalX, int globalY) {
        int chunkX = chunkX(globalX);
        int chunkY = chunkY(globalY);
        short[] chunk = chunks[chunkX + offset][chunkY + offset];
        return chunk[localY(globalY, chunkY) * chunkSize + localX(globalX, chunkX)];
    }

    @Override
    public short getValueOrDefault(int globalX, int globalY, short def) {
        short value = getValue(globalX, globalY);
        return value == DEAD_CELL ? def : value;
    }

    @Override
    public short[] getChunk(int chunkX, int chunkY) {
        return chunks[chunkX + offset][chunkY + offset];
    }

    @Override
    public short[] getChunk(long key) {
        return getChunk(coordinateAdapter.getX(key), coordinateAdapter.getY(key));
    }

    @Override
    public boolean containsChunk(int chunkX, int chunkY) {
        return chunkX >= -offset && chunkX <= offset && chunkY >= -offset && chunkY <= offset;
    }

    @Override
    public boolean containsChunk(long key) {
        return containsChunk(coordinateAdapter.getX(key), coordinateAdapter.getY(key));
    }

    @Override
    public boolean isChunkDirty(int chunkX, int chunkY) {
        return isDirty[chunkX + offset][chunkY + offset];
    }

    @Override
    public void markChunkClean(int chunkX, int chunkY) {
        isDirty[chunkX + offset][chunkY + offset] = false;
    }

    @Override
    public boolean isChunkDead(int chunkX, int chunkY) {
        return isDead[chunkX + offset][chunkY + offset];
    }

    @Override
    public boolean isChunkStable(int chunkX, int chunkY) {
        return isStable[chunkX + offset][chunkY + offset];
    }

    @Override
    public long getOccupiedCellCount() {
        return occupiedCellCount;
    }

    public void put(int globalX, int globalY, short value) {
        int chunkX = chunkX(globalX);
        int chunkY = chunkY(globalY);
        short[] chunk = chunks[chunkX + offset][chunkY + offset];
        chunk[localY(globalY, chunkY) * chunkSize + localX(globalX, chunkX)] = value;
    }

    public void remove(int globalX, int globalY) {
        put(globalX, globalY, DEAD_CELL);
    }

    public void replace(short[][][] chunks) {
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                isDead[x][y] = true;
                isDirty[x][y] = false;
                isStable[x][y] = true;
                for (int i = 0; i < chunkSize * chunkSize; i++) {
                    if (chunks[x][y][i] != DEAD_CELL) {
                        isDead[x][y] = false;
                        occupiedCellCount++;
                    }
                    if (this.chunks[x][y][i] != chunks[x][y][i]) {
                        isDirty[x][y] = true;
                        isStable[x][y] = false;
                    }
                    this.chunks[x][y][i] = chunks[x][y][i];
                }
            }
        }
    }

    public void clear() {
        for (int x = 0; x < size; x++) {
            Arrays.fill(isDirty[x], true);
            Arrays.fill(isDead[x], false);
            Arrays.fill(isStable[x], false);
            for (int y = 0; y < size; y++) {
                Arrays.fill(chunks[x][y], DEAD_CELL);
            }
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

    private int chunkX(int globalX) {
        return Math.floorDiv(globalX, chunkSize);
    }

    private int chunkY(int globalY) {
        return Math.floorDiv(globalY, chunkSize);
    }

    private int localX(int globalX, int chunkX) {
        return globalX - chunkX * chunkSize;
    }

    private int localY(int globalY, int chunkY) {
        return globalY - chunkY * chunkSize;
    }

}
