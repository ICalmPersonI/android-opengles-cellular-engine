package com.calmperson.spatial_grid.impl.grid

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.texture.Texture
import com.calmperson.spatial_grid.api.grid.SpatialGrid

public abstract class SpatialGrid : SpatialGrid {

    override val width: Int
        get() = _width
    override val height: Int
        get() = _height

    private val _width: Int
    private val _height: Int

    protected var texture: Texture

    public constructor(
        width: Int, height: Int,
        glObjectAllocator: GlObjectAllocator
    ) {
        this._width = width
        this._height = height
        this.texture = glObjectAllocator.createTexture(width, height)
    }

    override fun getSrcTextureHandle(): Long {
        return texture.handle
    }

    public override suspend fun bind() {
        texture.bind()
    }

    public override suspend fun attach(fbo: FrameBufferObject) {
        fbo.attachTexture(texture.handle)
    }

    public override suspend fun dispose() {
        texture.destroy()
    }
}