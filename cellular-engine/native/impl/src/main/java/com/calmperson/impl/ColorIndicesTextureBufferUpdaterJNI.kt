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
        dst: ByteBuffer, srcHandle: Long,
        srcStartChunkY: Int, srcStartChunkX: Int,
        regionSize: Int, regionChunkSize: Int, stride: Int,
    )
}