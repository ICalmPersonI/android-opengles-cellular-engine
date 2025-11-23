package com.calmperson.android_native_ops;

import com.calmperson.spatial_grid_processor.SpatialGridUtils;

import java.nio.ByteBuffer;

public class SpatialGridUtilsJNI implements SpatialGridUtils {

    static {
        System.loadLibrary("android_native_ops");
    }

    @Override
    public native void clear(ByteBuffer chunks, int chunksSize, ByteBuffer isDirty, int isDirtySize, byte defaultDeadCellSate);

    @Override
    public native void mergeBufferState(
            ByteBuffer isDirtyA, ByteBuffer isStableA,
            ByteBuffer isDirtyB, ByteBuffer isStableB,
            int flatInChunksSize
    );
}
