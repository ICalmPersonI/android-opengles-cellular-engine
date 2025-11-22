package com.calmperson.android_native_bridge;

import java.nio.ByteBuffer;

public interface ColorIndicesTextureBufferUpdater {
    void update(
            ByteBuffer buffer,
            int startChunkY, int startChunkX, int simulationWidthInChunks, int regionSize,
            int scaledChunkSizeLog2, byte[] source, int stride
    );
}