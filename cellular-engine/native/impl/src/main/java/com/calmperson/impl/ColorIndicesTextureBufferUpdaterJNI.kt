package com.calmperson.impl

import com.calmperson.api.ColorIndicesTextureBufferUpdater
import java.nio.ByteBuffer

class ColorIndicesTextureBufferUpdaterJNI : ColorIndicesTextureBufferUpdater {

    companion object {
        init {
            System.loadLibrary("native_impl")
        }
    }

    external override fun update(
        dst: ByteBuffer,
        srcHandle: Long,
        startChunkY: Int,
        startChunkX: Int,
        simulationWidthInChunks: Int,
        regionSize: Int,
        scaledChunkSizeLog2: Int,
        stride: Int,
    );
}