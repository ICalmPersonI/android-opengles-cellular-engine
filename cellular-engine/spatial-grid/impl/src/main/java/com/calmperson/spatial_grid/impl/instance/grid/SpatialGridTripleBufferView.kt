package com.calmperson.spatial_grid.impl.instance.grid

import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.thread_safe_triple_buffer.ThreadSafeTripleBuffer
import com.calmperson.spatial_grid.api.SpatialGrid

internal class SpatialGridTripleBufferView(
    private val front: SpatialGridImpl,
    private val pending: SpatialGridImpl,
    private val back: SpatialGridImpl
) : ThreadSafeTripleBuffer<SpatialGrid, SpatialGridImpl>(front, pending, back) {

    fun release(): Array<GlObject> = front.release() + pending.release() + back.release()

}