package com.calmperson.api.gl.texture

import com.calmperson.api.gl.GlObject
import java.nio.ByteBuffer

interface Texture : GlObject {
    suspend fun write(startX: Int, startY: Int, width: Int, height: Int, buffer: ByteBuffer)
    suspend fun write(x: Int, y: Int, value: Byte)
}