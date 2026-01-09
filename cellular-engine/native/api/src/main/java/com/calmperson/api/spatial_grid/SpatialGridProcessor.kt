package com.calmperson.api.spatial_grid

import com.calmperson.api.NativeObject
import com.calmperson.rule.api.Rule
import kotlinx.coroutines.CoroutineScope
import java.nio.ByteBuffer

interface SpatialGridProcessor : NativeObject {
    val scope: CoroutineScope
    fun process(readBufferHandle: Long, writeBufferHandle: Long, cellStateCount: ByteBuffer, rule: Rule)
}