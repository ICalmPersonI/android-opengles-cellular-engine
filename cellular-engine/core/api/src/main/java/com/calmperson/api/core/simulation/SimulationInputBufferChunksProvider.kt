package com.calmperson.api.core.simulation

import java.nio.ByteBuffer

public interface SimulationInputBufferChunksProvider {
    public fun isEmpty(): Boolean
    public fun getChunk(chunkX: Int, chunkY: Int): ByteBuffer?
}