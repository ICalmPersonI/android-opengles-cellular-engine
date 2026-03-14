package com.calmperson.spatial_grid.impl.instance.input_buffer

import com.calmperson.api.gl.thread_safe_double_buffer.ThreadSafeDoubleBuffer
import com.calmperson.spatial_grid.api.SpatialGridInputBuffer

internal class SpatialGridInputDoubleBufferView(
    private val front: SpatialGridInputBufferImpl,
    private val back: SpatialGridInputBufferImpl
) : ThreadSafeDoubleBuffer<SpatialGridInputBuffer, SpatialGridInputBufferImpl>(front, back) {

    override fun release() {
        front.clear()
        back.clear()
    }
}