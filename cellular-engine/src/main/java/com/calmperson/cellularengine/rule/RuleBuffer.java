package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import java.util.Arrays;


public class RuleBuffer {

    private final short[] EMPTY_CHUNK_ARRAY;

    private final short[][] chunks;
    private final int size;
    private final int chunkSize;
    private final int chunkSizeLog2;
    private final int offset;
    private boolean empty = true;

    public RuleBuffer(int size, int chunkSize) {
        this.size = size + 1;
        this.chunkSize = chunkSize;
        this.chunkSizeLog2 = (int) (Math.log(chunkSize) / Math.log(2));
        this.chunks = new short[this.size * this.size][chunkSize * chunkSize];
        this.offset = size / 2;

        this.EMPTY_CHUNK_ARRAY = new short[chunkSize * chunkSize];
        Arrays.fill(EMPTY_CHUNK_ARRAY, DEAD_CELL);

        clear();
    }

    public void put(int globalX, int globalY, short value) {
        int chunkX = globalX >> chunkSizeLog2;
        int chunkY = globalY >> chunkSizeLog2;
        short[] chunk = chunks[(chunkY + offset) * size + (chunkX + offset)];
        chunk[(globalY & (chunkSize - 1)) * chunkSize + (globalX & (chunkSize - 1))] = value;
    }

    public void clear() {
        for (int i = 0; i < size * size; i++) {
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
        }
        //empty = true;
    }

    public short[][] getChunks() {
        return chunks;
    }

    public boolean isEmpty() {
        return empty;
    }

}
