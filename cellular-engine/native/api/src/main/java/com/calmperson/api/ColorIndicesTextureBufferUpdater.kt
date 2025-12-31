package com.calmperson.api

import java.nio.ByteBuffer

interface ColorIndicesTextureBufferUpdater {
    fun update(
        dst: ByteBuffer, srcHandle: Long,
        startChunkY: Int, startChunkX: Int, simulationWidthInChunks: Int, regionSize: Int,
        scaledChunkSizeLog2: Int, stride: Int,
    )
}