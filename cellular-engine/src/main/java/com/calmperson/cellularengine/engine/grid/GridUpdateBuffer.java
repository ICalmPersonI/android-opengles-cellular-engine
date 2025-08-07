package com.calmperson.cellularengine.engine.grid;

import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.engine.core.UpdateBuffer;

import java.util.Arrays;


public class GridUpdateBuffer extends UpdateBuffer {
    private final byte[] EMPTY_CHUNK_ARRAY;

    public GridUpdateBuffer(int size, int chunkSize) {
        super(size, chunkSize);
        this.EMPTY_CHUNK_ARRAY = new byte[chunkSize * chunkSize];
        clear();
    }


    public final void clear() {
        System.arraycopy(EMPTY_IS_DIRTY_CHUNK_ARRAY, 0, isChunkDirty, 0, this.size * this.size);
        for (int i = 0; i < size * size; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
            System.arraycopy(EMPTY_CHUNK_ARRAY, 0, chunks[i], 0, chunkSize * chunkSize);
        }
    }

    public final void copyFrom(MutableSpatialGrid from) {
        Arrays.fill(isChunkDirty, true);
        byte[][] source = from.getChunks();
        for (int i = 0; i < size * size; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
            for (int j = 0; j < chunkSize * chunkSize; j++) {
                this.chunks[i][j] = source[i][j];
                statistic[i][source[i][j]]++;
            }
        }
    }

}
