package com.calmperson.simulation.impl.spatial_grid

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.simulation.api.spatial_grid.InitialContent
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.impl.spatial_grid.InitialContentImpl.apply
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer

class SpatialGridTripleBufferFactoryImpl(
    private val glContextExecutor: OffRenderGlContextExecutor,
    private val glObjectAllocator: GlObjectAllocator
) : SpatialGridTripleBufferFactory<SpatialGridImpl> {

    override fun create(
        width: Int,
        height: Int,
        initialContent: InitialContent,
    ): ThreadSafeTripleBuffer<SpatialGrid, SpatialGridImpl> {
        val tripleBuffer = SpatialGridTripleBuffer(glContextExecutor) {
            SpatialGridImpl(
                width, height,
                glObjectAllocator,
            )
        }
        glContextExecutor.runBlocking {
            initialContent.apply(tripleBuffer)
        }
        return tripleBuffer
    }

}