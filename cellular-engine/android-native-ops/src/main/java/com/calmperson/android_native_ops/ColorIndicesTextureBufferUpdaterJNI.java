package com.calmperson.android_native_ops;

import com.calmperson.android_native_bridge.ColorIndicesTextureBufferUpdater;

import java.nio.ByteBuffer;

public class ColorIndicesTextureBufferUpdaterJNI implements ColorIndicesTextureBufferUpdater {

    static {
        System.loadLibrary("android_native_ops");
    }

    @Override
    public native void update(
            ByteBuffer buffer,
            int startChunkY, int startChunkX, int simulationWidthInChunks, int regionSize,
            int scaledChunkSizeLog2, byte[] source, int stride
    );
}