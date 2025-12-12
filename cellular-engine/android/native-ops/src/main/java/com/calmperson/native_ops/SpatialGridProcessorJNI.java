package com.calmperson.native_ops;

import com.calmperson.spatial_grid_processor.SpatialGridProcessor;

import java.nio.ByteBuffer;

public class SpatialGridProcessorJNI implements SpatialGridProcessor {

    static {
        System.loadLibrary("android_native_ops");
    }

    @Override
    public native void process(
            ByteBuffer read, ByteBuffer readIsStable, ByteBuffer back, ByteBuffer backIsDirty, ByteBuffer cellStateCount,
            long ruleHandle,
            int widthInChunk, int heightInChunks
    );


}
