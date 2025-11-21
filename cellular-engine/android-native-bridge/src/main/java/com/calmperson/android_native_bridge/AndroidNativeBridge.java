package com.calmperson.android_native_bridge;

import java.nio.ByteBuffer;

public interface AndroidNativeBridge {
    void copy(ByteBuffer buffer, int bufferOffset, int atlasPixelSize, byte[] chunksArr, int chunkOffset, int chunkSize);
    void strideCopy(ByteBuffer buffer, int bufferOffset, int atlasPixelSize, byte[] chunksArr, int chunkOffset, int step, int chunkSize, int chunkSizeLog2);
}