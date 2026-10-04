package com.calmperson.spatial_grid.impl.context

import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.api.gl.gl_object.texture.TextureReadBuffer
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.spatial_grid.api.SpatialGridBounds
import com.calmperson.spatial_grid.api.SpatialGridContext
import com.calmperson.spatial_grid.api.tile.TileArray
import com.calmperson.spatial_grid.impl.context.bounds.SpatialGridBoundsImpl
import com.calmperson.spatial_grid.impl.context.grid.SpatialGridDoubleBuffer
import com.calmperson.spatial_grid.impl.context.grid.SpatialGridTripleBufferView
import com.calmperson.spatial_grid.impl.context.input_buffer.SpatialGridInputBufferImpl
import com.calmperson.spatial_grid.impl.context.grid.SpatialGridImpl
import com.calmperson.spatial_grid.impl.context.input_buffer.SpatialGridInputDoubleBufferView
import kotlin.random.Random

internal class SpatialGridContextImpl(
    override val size: TileArray,
    override val bounds: SpatialGridBounds,
    override val spatialGridTripleBufferView: SpatialGridTripleBufferView,
    override val inputDoubleBufferView: SpatialGridInputDoubleBufferView,
    val spatialGridDoubleBuffer: SpatialGridDoubleBuffer,
    val inputBuffer: SpatialGridInputBufferImpl,
    val writeBuffer: TextureWriteBuffer,
    val readBuffer: TextureReadBuffer,
) : SpatialGridContext {

    override val colors: List<Color>
        get() = _colors

    @Volatile
    private var _colors: List<Color> = run {
        val random = Random(2)
        List(255) { Color.randomColor(random) }
    }

    companion object {

        private const val INPUT_BUFFER_CAPACITY = 10

        fun create(
            size: TileArray,
            glObjectFactory: GlObjectFactory
        ): SpatialGridContextImpl {
            return SpatialGridContextImpl(
                size = size,
                bounds = SpatialGridBoundsImpl(0, 0, size.tileCount, size.tileCount),
                spatialGridTripleBufferView = SpatialGridTripleBufferView(
                    front = SpatialGridImpl(size, glObjectFactory),
                    pending = SpatialGridImpl(size, glObjectFactory),
                    back = SpatialGridImpl(size, glObjectFactory)
                ),
                spatialGridDoubleBuffer = SpatialGridDoubleBuffer(
                    read = SpatialGridImpl(size, glObjectFactory),
                    write = SpatialGridImpl(size, glObjectFactory)
                ),
                inputDoubleBufferView = SpatialGridInputDoubleBufferView(
                    front = SpatialGridInputBufferImpl(size, INPUT_BUFFER_CAPACITY),
                    back = SpatialGridInputBufferImpl(size, INPUT_BUFFER_CAPACITY),
                ),
                inputBuffer = SpatialGridInputBufferImpl(size, INPUT_BUFFER_CAPACITY),
                writeBuffer = glObjectFactory.createTextureWriteBuffer(size.length,size.length, Texture.Format.GL_RED_INTEGER),
                readBuffer = glObjectFactory.createTextureReadBuffer(size.length, size.length, Texture.Format.GL_RED_INTEGER)
            )
        }
    }

    override suspend fun release() {
        spatialGridTripleBufferView.release()
        spatialGridDoubleBuffer.release()
        writeBuffer.destroy()
        readBuffer.destroy()
    }

    fun setColors(colors: List<Color>) {
        _colors = colors
    }

}