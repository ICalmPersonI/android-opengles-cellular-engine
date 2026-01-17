package com.calmperson.spatial_grid.impl.grid

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.spatial_grid.api.grid.InitialContent
import com.calmperson.spatial_grid.api.grid.SpatialGridTripleBufferFactory
import com.calmperson.spatial_grid.impl.grid.InitialContentImpl.apply

class SpatialGridTripleBufferFactoryImpl(
    private val glContextExecutor: OffRenderGlContextExecutor,
    private val glObjectAllocator: GlObjectAllocator
) : SpatialGridTripleBufferFactory {
    override fun create(
        width: Int,
        height: Int,
        initialContent: InitialContent,
    ): SpatialGridTripleBuffer {
        val tripleBuffer = SpatialGridTripleBuffer(glContextExecutor) {
            MutableSpatialGrid(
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