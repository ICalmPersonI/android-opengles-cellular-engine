package com.calmperson.spatial_grid.impl.instance.grid

import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.thread_safe_double_buffer.ThreadSafeDoubleBuffer
import com.calmperson.spatial_grid.api.SpatialGrid

internal class SpatialGridDoubleBufferView(
    val front: SpatialGridImpl,
    val back: SpatialGridImpl
) : ThreadSafeDoubleBuffer<SpatialGrid, SpatialGridImpl>(front, back) {

    fun release(): Array<GlObject> = front.release() + back.release()

}