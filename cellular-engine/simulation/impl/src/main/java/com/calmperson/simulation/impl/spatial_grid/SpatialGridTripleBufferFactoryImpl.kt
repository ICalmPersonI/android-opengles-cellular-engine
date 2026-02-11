package com.calmperson.simulation.impl.spatial_grid

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.simulation.api.spatial_grid.InitialContent
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.tile.TileSize
import com.calmperson.simulation.impl.spatial_grid.InitialContentImpl.apply
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer

internal class SpatialGridTripleBufferFactoryImpl(
    private val glContextExecutor: OffRenderGlContextExecutor,
    private val glObjectAllocator: GlObjectAllocator
) : SpatialGridTripleBufferFactory<SpatialGridImpl> {

    override fun create(
        width: Int,
        height: Int,
        tileSize: TileSize,
        initialContent: InitialContent,
    ): ThreadSafeTripleBuffer<SpatialGrid, SpatialGridImpl> {
        val tripleBuffer = SpatialGridTripleBuffer(glContextExecutor) {
            SpatialGridImpl(
                width, height,
                tileSize,
                glObjectAllocator,
            )
        }
        glContextExecutor.runBlocking {
            initialContent.apply(tripleBuffer) { glObjectAllocator.createFence() }
        }
        return tripleBuffer
    }

}