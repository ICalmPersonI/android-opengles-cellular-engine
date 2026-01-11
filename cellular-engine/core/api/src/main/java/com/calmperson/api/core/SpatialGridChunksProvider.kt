package com.calmperson.api.core

import java.nio.ByteBuffer

public interface SpatialGridChunksProvider {
    public fun getChunksBuffer(): ByteBuffer
}