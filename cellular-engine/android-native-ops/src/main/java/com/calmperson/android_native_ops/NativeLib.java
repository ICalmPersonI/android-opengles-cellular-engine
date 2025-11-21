package com.calmperson.android_native_ops;

import com.calmperson.android_native_bridge.AndroidNativeBridge;

import java.nio.ByteBuffer;

public class NativeLib implements AndroidNativeBridge {

    // Used to load the 'android_native_ops' library on application startup.
    static {
        System.loadLibrary("android_native_ops");
    }

    /**
     * A native method that is implemented by the 'android_native_ops' native library,
     * which is packaged with this application.
     */
    @Override
    public native void copy(ByteBuffer buffer, int bufferOffset, int atlasPixelSize, byte[] chunksArr, int chunkOffset, int chunkSize);

    @Override
    public native void strideCopy(ByteBuffer buffer, int bufferOffset, int atlasPixelSize, byte[] chunksArr, int chunkOffset, int step, int chunkSize, int chunkSizeLog2);
}