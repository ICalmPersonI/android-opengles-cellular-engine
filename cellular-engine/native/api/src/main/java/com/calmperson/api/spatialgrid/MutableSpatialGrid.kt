package com.calmperson.api

import java.nio.ByteBuffer

interface MutableSpatialGrid : SpatialGrid {
    fun put(x: Int, y: Int, value: Byte)
    fun put(chunkX: Int, chunkY: Int, chunk: ByteBuffer)
    fun replaceWith(src: SpatialGrid)
    fun merge(src: SpatialGrid)
    fun clear()
}