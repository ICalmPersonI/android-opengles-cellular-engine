package com.calmperson.android_native_ops;

import com.calmperson.spatial_grid_processor.SpatialGridUtils;

import java.nio.ByteBuffer;

public class SpatialGridUtilsJNI implements SpatialGridUtils {

    static {
        System.loadLibrary("android_native_ops");
    }

    @Override
    public native void clear(
            ByteBuffer chunks, int chunksSize,
            ByteBuffer isDirty, int isDirtySize,
            byte defaultDeadCellSate
    );

    @Override
    public native void mergeBufferState(
            ByteBuffer isDirtySrc, ByteBuffer isStableSrc,
            ByteBuffer isDirtyDst, ByteBuffer isStableDst,
            int flatInChunksSize
    );

    @Override
    public native void put(int dstOffset, ByteBuffer src, ByteBuffer dst);

    @Override
    public native void copy(
            ByteBuffer chunksSrc, ByteBuffer chunksDst, int size,
            ByteBuffer isDirtySrc, ByteBuffer isDirtyDst,
            ByteBuffer isStableSrc, ByteBuffer isStableDst,
            int flatInChunksSize
    );
}
