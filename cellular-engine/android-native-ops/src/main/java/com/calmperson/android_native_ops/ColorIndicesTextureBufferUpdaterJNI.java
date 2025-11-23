package com.calmperson.android_native_ops;

import com.calmperson.android_native_bridge.ColorIndicesTextureBufferUpdater;

import java.nio.ByteBuffer;

public class ColorIndicesTextureBufferUpdaterJNI implements ColorIndicesTextureBufferUpdater {

    static {
        System.loadLibrary("android_native_ops");
    }

    @Override
    public native void update(
            ByteBuffer destination, ByteBuffer source,
            int startChunkY, int startChunkX, int simulationWidthInChunks, int regionSize,
            int scaledChunkSizeLog2, int stride
    );
}