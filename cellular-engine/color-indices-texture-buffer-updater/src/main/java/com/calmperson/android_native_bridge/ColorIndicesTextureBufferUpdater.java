package com.calmperson.android_native_bridge;

import java.nio.ByteBuffer;

public interface ColorIndicesTextureBufferUpdater {
    void update(
            ByteBuffer destination, ByteBuffer source,
            int startChunkY, int startChunkX, int simulationWidthInChunks, int regionSize,
            int scaledChunkSizeLog2, int stride
    );
}