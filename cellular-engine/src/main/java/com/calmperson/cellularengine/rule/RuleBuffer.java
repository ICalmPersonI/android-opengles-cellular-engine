package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import java.util.Arrays;


public class RuleBuffer {

    private final short[][][] chunks;
    private final int size;
    private final int chunkSize;
    private final int offset;
    private boolean empty = true;

    public RuleBuffer(int size, int chunkSize) {
        this.size = size + 1;
        this.chunkSize = chunkSize;
        this.chunks = new short[this.size][this.size][chunkSize * chunkSize];
        this.offset = size / 2;
        clear();
    }

    public void put(int globalX, int globalY, short value) {
        empty = false;
        int chunkX = chunkX(globalX);
        int chunkY = chunkY(globalY);
        short[] chunk = chunks[chunkX + offset][chunkY + offset];
        chunk[localY(globalY, chunkY) * chunkSize + localX(globalX, chunkX)] = value;
    }

    public void clear() {
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                Arrays.fill(chunks[x][y], DEAD_CELL);
            }
        }
        //empty = true;
    }

    public short[][][] getChunks() {
        return chunks;
    }

    public boolean isEmpty() {
        return empty;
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
