package com.calmperson.spatial_grid.impl.instance.grid

import com.calmperson.api.gl.gl_object.GlObject

internal class SpatialGridDoubleBuffer(
    private var read: SpatialGridImpl,
    private var write: SpatialGridImpl
) {

    fun getReadBuffer(): SpatialGridImpl {
        return read
    }

    fun getWriteBuffer(): SpatialGridImpl {
        return write
    }

    fun swap() {
        val temp = read
        read = write
        write = temp
    }

    fun release(): Array<GlObject> = read.release() + write.release()
}