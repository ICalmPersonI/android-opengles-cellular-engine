package com.calmperson.impl.spatial_grid

import com.calmperson.api.spatial_grid.MutableSpatialGrid
import com.calmperson.api.spatial_grid.SpatialGrid
import java.nio.ByteBuffer

class SpatialGridImpl : MutableSpatialGrid {

    companion object {
        init {
            System.loadLibrary("native_impl")
        }
    }

    override val handle: Long

    constructor(widthInChunks: Int, heightInChunks: Int) {
        this.handle = create(widthInChunks, heightInChunks)
    }

    override fun getWidth(): Int {
        return getWidth(handle)
    }

    override fun getChunksPtr(): Long {
        return getChunksPtr(handle)
    }

    override fun put(x: Int, y: Int, value: Byte) {
        put(handle, x, y, value)
    }

    override fun put(chunkX: Int, chunkY: Int, chunk: ByteBuffer) {
        putChunk(handle, chunkX, chunkY, chunk)
    }

    override fun replaceWith(src: SpatialGrid) {
        replaceWith(handle, src.handle)
    }

    override fun merge(src: SpatialGrid) {
        merge(handle, src.handle)
    }

    override fun clear() {
        clear(handle)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun create(widthInChunks: Int, heightInChunks: Int): Long
    private external fun getWidth(handle: Long): Int
    private external fun getChunksPtr(handle: Long): Long
    private external fun put(handle: Long, x: Int, y: Int, value: Byte)
    private external fun putChunk(handle: Long, chunkX: Int, chunkY: Int, chunk: ByteBuffer)
    private external fun replaceWith(handle: Long, srcHandle: Long)
    private external fun merge(handle: Long, srcHandle: Long)
    private external fun clear(handle: Long)
    private external fun destroy(handle: Long)

}