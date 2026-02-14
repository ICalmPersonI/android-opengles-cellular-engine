package com.calmperson.simulation.impl.spatial_grid

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.simulation.api.spatial_grid.InitialContent
import com.calmperson.simulation.api.spatial_grid.SpatialGrid
import com.calmperson.simulation.api.tile.TileSize
import com.calmperson.simulation.impl.spatial_grid.InitialContentImpl.apply
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer

internal class SpatialGridTripleBufferFactoryImpl(
    private val glObjectAllocator: GlObjectAllocator
) : SpatialGridTripleBufferFactory<SpatialGridImpl> {

    override suspend fun create(
        width: Int,
        height: Int,
        tileSize: TileSize,
        initialContent: InitialContent,
    ): ThreadSafeTripleBuffer<SpatialGrid, SpatialGridImpl> {
        val tripleBuffer = SpatialGridTripleBuffer {
            SpatialGridImpl(
                width, height,
                tileSize,
                glObjectAllocator,
            )
        }

        initialContent.apply(tripleBuffer) { glObjectAllocator.createFence() }

        return tripleBuffer
    }

}