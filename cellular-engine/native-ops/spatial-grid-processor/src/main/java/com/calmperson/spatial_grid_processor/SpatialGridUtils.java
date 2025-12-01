package com.calmperson.spatial_grid_processor;

import java.nio.ByteBuffer;

public interface SpatialGridUtils {
    void clear(
            ByteBuffer chunks, int chunksSize,
            ByteBuffer isDirty, int isDirtySize,
            byte defaultDeadCellSate
    );
    void mergeBufferState(
            ByteBuffer isDirtySrc, ByteBuffer isStableSrc,
            ByteBuffer isDirtyDst, ByteBuffer isStableDst,
            int flatInChunksSize
    );
    void put(int dstOffset, ByteBuffer src, ByteBuffer dst);
    void copy(
            ByteBuffer chunksSrc, ByteBuffer chunksDst, int size,
            ByteBuffer isDirtySrc, ByteBuffer isDirtyDst,
            ByteBuffer isStableSrc, ByteBuffer isStableDst,
            int flatInChunksSize
    );
}
