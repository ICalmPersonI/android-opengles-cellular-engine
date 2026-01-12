package com.calmperson.impl.gl.texture

import com.calmperson.api.gl.texture.Texture
import java.nio.ByteBuffer

public class TextureImpl : Texture {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long

    constructor(width: Int, height: Int) {
        this.handle = create(width, height)
    }

    override fun bind() {
        bind(handle)
    }

    override fun write(startX: Int, startY: Int, width: Int, height: Int, buffer: ByteBuffer) {
        write(handle, startX, startY, width, height, buffer)
    }

    override fun write(x: Int, y: Int, value: Byte) {
        writeValue(handle, x, y, value)
    }

    override fun copy(dst: Texture) {
        copy(handle, dst.handle)
    }

    override fun destroy() {
        destroy(handle)
    }

    private external fun create(width: Int, height: Int): Long
    private external fun bind(handle: Long)
    private external fun write(handle: Long, startX: Int, startY: Int, width: Int, height: Int, buffer: ByteBuffer)
    private external fun writeValue(handle: Long, x: Int, y: Int, value: Byte)
    private external fun copy(handle: Long, dst: Long)
    private external fun destroy(handle: Long)
}