package com.calmperson.api.gl.texture

import com.calmperson.api.gl.NativeObject
import java.nio.ByteBuffer

interface Texture : NativeObject {
    fun bind()
    fun write(startX: Int, startY: Int, width: Int, height: Int, buffer: ByteBuffer)
    fun write(x: Int, y: Int, value: Byte)
    fun copy(dst: Texture)
}