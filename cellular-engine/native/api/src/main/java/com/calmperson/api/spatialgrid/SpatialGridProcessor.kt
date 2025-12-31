package com.calmperson.api.spatialgrid

import com.calmperson.rule.api.Rule
import java.nio.ByteBuffer

interface SpatialGridProcessor {
    val handle: Long
    fun process(readBufferHandle: Long, writeBufferHandle: Long, cellStateCount: ByteBuffer, rule: Rule)
    fun destroy()
}