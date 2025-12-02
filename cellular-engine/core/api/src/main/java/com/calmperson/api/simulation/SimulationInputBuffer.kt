package com.calmperson.api.simulation

import java.nio.ByteBuffer

public interface SimulationInputBuffer {
    public fun isEmpty(): Boolean
    public fun getChunk(chunkX: Int, chunkY: Int): ByteBuffer?
}