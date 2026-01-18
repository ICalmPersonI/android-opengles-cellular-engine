package com.calmperson.simulation.impl.grid

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.simulation.api.grid.InitialContent
import com.calmperson.simulation.api.grid.SpatialGrid
import com.calmperson.simulation.api.grid.SpatialGridTripleBufferFactory
import com.calmperson.simulation.impl.grid.InitialContentImpl.apply
import com.calmperson.triple_buffer.TripleBuffer

class SpatialGridTripleBufferFactoryImpl(
    private val glContextExecutor: OffRenderGlContextExecutor,
    private val glObjectAllocator: GlObjectAllocator
) : SpatialGridTripleBufferFactory {

    override fun create(
        width: Int,
        height: Int,
        initialContent: InitialContent,
    ): TripleBuffer<SpatialGrid> {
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