package com.calmperson.api

import java.nio.ByteBuffer

public interface SpatialGridChunksProvider {
    public fun getChunksBuffer(): ByteBuffer
}