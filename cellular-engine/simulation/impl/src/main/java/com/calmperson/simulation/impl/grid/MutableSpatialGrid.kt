package com.calmperson.simulation.impl.grid

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.texture.Texture
import com.calmperson.simulation.api.grid.SpatialGrid
import java.nio.ByteBuffer

public class MutableSpatialGrid : SpatialGrid {

    override val width: Int
    override val height: Int

    private var texture: Texture

    public constructor(
        width: Int, height: Int,
        glObjectAllocator: GlObjectAllocator
    ) {
        this.width = width
        this.height = height
        this.texture = glObjectAllocator.createTexture(
            width, height,
            Texture.InternalFormat.GL_R8UI, Texture.Format.GL_RED_INTEGER
        )
    }

    override fun getSrcTextureHandle(): Long {
        return texture.handle
    }

    public override suspend fun bind() {
        texture.bind()
    }

    public override suspend fun bind(index: Int) {
        texture.bind(index)
    }

    public override suspend fun attach(fbo: FrameBufferObject) {
        fbo.attachTexture(texture.handle)
    }

    public override suspend fun dispose() {
        texture.destroy()
    }

    public suspend fun put(xOffset: Int, yOffset: Int, width: Int, height: Int, buffer: ByteBuffer): Unit  {
        texture.write(xOffset, yOffset, width, height, buffer)
    }

    public suspend fun put(x: Int, y: Int, value: Byte): Unit {
        texture.write(x, y, value)
    }

    public fun swap(with: MutableSpatialGrid): Unit {
        val temp = texture
        texture = with.texture
        with.texture = temp
    }

}