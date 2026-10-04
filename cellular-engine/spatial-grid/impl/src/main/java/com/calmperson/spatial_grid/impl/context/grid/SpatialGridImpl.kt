package com.calmperson.spatial_grid.impl.context.grid

import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.spatial_grid.api.SpatialGrid
import com.calmperson.spatial_grid.api.tile.TileArray

internal class SpatialGridImpl(
    size: TileArray,
    glObjectFactory: GlObjectFactory,
) : SpatialGrid {

    private var texture: Texture = glObjectFactory.createTexture(
        size.length, size.length,
        Texture.InternalFormat.GL_R8UI, Texture.Format.GL_RED_INTEGER
    )

    override fun bind() {
        texture.bind()
    }

    override fun bind(index: Int) {
        texture.bind(index)
    }

    override fun attach(fbo: FrameBufferObject, index: Int) {
        fbo.attachTexture(texture, index)
    }

    override fun release(): Array<GlObject> = arrayOf(texture)

}