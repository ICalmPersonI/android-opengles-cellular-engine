package com.calmperson.cellularengine.engine.line;


import com.calmperson.cellularengine.engine.core.UpdateBuffer;


public class LineUpdateBuffer extends UpdateBuffer {

    public LineUpdateBuffer(int size, int chunkSize) {
        super(size, chunkSize);
        clear();
    }


    @Override
    public final void clear() {
        System.arraycopy(EMPTY_IS_DIRTY_CHUNK_ARRAY, 0, isChunkDirty, 0, this.size * this.size);
        for (int i = 0; i < size * size; i++) {
            System.arraycopy(EMPTY_CHUNK_STAT_ARRAY, 0, statistic[i], 0, Byte.MAX_VALUE);
        }
    }

}
