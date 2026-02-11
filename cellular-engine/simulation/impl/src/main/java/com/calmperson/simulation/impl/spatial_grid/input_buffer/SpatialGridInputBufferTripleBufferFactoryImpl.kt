package com.calmperson.simulation.impl.spatial_grid.input_buffer

import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.api.tile.TileSize
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer

internal class SpatialGridInputBufferTripleBufferFactoryImpl : SpatialGridInputBufferTripleBufferFactory<SpatialGridInputBufferImpl> {
    override fun create(
        tileSize: TileSize,
        widthInTiles: Int,
        heightInTiles: Int,
        capacity: Int
    ): ThreadSafeTripleBuffer<SpatialGridInputBuffer, SpatialGridInputBufferImpl> {
        return SpatialGridInputTripleBuffer {
            SpatialGridInputBufferImpl(tileSize, widthInTiles, heightInTiles, capacity)
        }
    }
}