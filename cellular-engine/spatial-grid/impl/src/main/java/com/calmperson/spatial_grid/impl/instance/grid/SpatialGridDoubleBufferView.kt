package com.calmperson.spatial_grid.impl.instance.grid

import com.calmperson.api.gl.thread_safe_double_buffer.ThreadSafeDoubleBuffer
import com.calmperson.spatial_grid.api.SpatialGrid

internal class SpatialGridDoubleBufferView(
    private val front: SpatialGridImpl,
    private val back: SpatialGridImpl
) : ThreadSafeDoubleBuffer<SpatialGrid, SpatialGridImpl>(front, back) {
    override fun release() {
        front.release()
        back.release()
    }
}