package com.calmperson.api

import java.nio.ByteBuffer

public interface SpatialGrid {
    public fun getChunksBuffer(): ByteBuffer
}