package com.calmperson.api

import java.nio.ByteBuffer

interface ColorIndicesTextureBufferUpdater {
    fun update(
        dst: ByteBuffer, srcHandle: Long,
        srcStartChunkY: Int, srcStartChunkX: Int,
        regionSize: Int, regionChunkSize: Int, stride: Int,
    )
}