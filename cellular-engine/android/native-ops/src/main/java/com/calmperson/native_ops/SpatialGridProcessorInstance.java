package com.calmperson.native_ops;

import com.calmperson.rule.api.Rule;
import com.calmperson.spatial_grid_processor.SpatialGridProcessor;

import java.nio.ByteBuffer;

public class SpatialGridProcessorInstance implements SpatialGridProcessor {

    static {
        System.loadLibrary("android_native_ops");
    }

    private final long handle;

    public SpatialGridProcessorInstance() {
        this.handle = create();
    }

    @Override
    public void process(
            ByteBuffer read, ByteBuffer readIsStable, ByteBuffer back, ByteBuffer backIsDirty, ByteBuffer cellStateCount,
            int widthInChunk, int heightInChunks,
            Rule rule
    ) {
        process(
                handle,
                read, readIsStable,
                back, backIsDirty,
                cellStateCount,
                widthInChunk, heightInChunks,
                rule.getFragmentShader()
        );
    }

    @Override
    public void destroy() {
        destroy(handle);
    }

    private native void process(
            long handle,
            ByteBuffer read, ByteBuffer readIsStable, ByteBuffer back, ByteBuffer backIsDirty, ByteBuffer cellStateCount,
            int widthInChunk, int heightInChunks,
            String fragmentShader
    );
    private native long create();
    private native void destroy(long handle);

}
