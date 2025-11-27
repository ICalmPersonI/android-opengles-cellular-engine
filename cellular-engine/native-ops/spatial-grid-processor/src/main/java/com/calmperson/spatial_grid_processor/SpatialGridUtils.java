package com.calmperson.spatial_grid_processor;

import java.nio.ByteBuffer;

public interface SpatialGridUtils {
    void clear(ByteBuffer chunks, int chunksSize, ByteBuffer isDirty, int isDirtySize, byte defaultDeadCellSate);
    void mergeBufferState(
            ByteBuffer isDirtyA, ByteBuffer isStableA,
            ByteBuffer isDirtyB, ByteBuffer isStableB,
            int flatInChunksSize
    );
}
