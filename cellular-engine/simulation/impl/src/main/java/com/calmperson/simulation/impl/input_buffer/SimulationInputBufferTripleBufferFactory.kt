package com.calmperson.simulation.impl.input_buffer

import com.calmperson.simulation.api.simulation.input_buffer.SimulationInputBuffer
import com.calmperson.simulation.api.tile.TileSize
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer

interface SimulationInputBufferTripleBufferFactory<T : SimulationInputBuffer> {
    fun create(
        tileSize: TileSize,
        widthInTiles: Int,
        heightInTiles: Int,
        capacity: Int
    ): ThreadSafeTripleBuffer<SimulationInputBuffer, T>
}