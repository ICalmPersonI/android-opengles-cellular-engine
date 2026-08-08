package com.calmperson.spatial_grid.impl.instance

import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.api.gl.gl_object.texture.TextureReadBuffer
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.cell_state_color_table.CellStateColorTableImpl
import com.calmperson.spatial_grid.impl.instance.grid.SpatialGridDoubleBuffer
import com.calmperson.spatial_grid.impl.instance.grid.SpatialGridTripleBufferView
import com.calmperson.spatial_grid.impl.instance.input_buffer.SpatialGridInputBufferImpl
import com.calmperson.spatial_grid.impl.instance.grid.SpatialGridImpl
import com.calmperson.spatial_grid.impl.instance.input_buffer.SpatialGridInputDoubleBufferView

internal class SpatialGridInstanceImpl(
    override val id: Long,
    override val spatialGridTripleBufferView: SpatialGridTripleBufferView,
    override val inputDoubleBufferView: SpatialGridInputDoubleBufferView,
    val spatialGridDoubleBuffer: SpatialGridDoubleBuffer,
    val inputBuffer: SpatialGridInputBufferImpl,
    val writeBuffer: TextureWriteBuffer,
    val readBuffer: TextureReadBuffer,
) : SpatialGridInstance {

    override val cellStateColorTable: CellStateColorTable
        get() = _cellStateColorTable

    @Volatile
    private var _cellStateColorTable: CellStateColorTable = CellStateColorTableImpl()

    companion object {

        private const val INPUT_BUFFER_CAPACITY = 10

        fun create(
            id: Long, width: Int, height: Int, tileSize: TileSize,
            glObjectFactory: GlObjectFactory
        ): SpatialGridInstanceImpl {
            val widthInTiles = tileSize.sizeInTiles(width)
            val heightInTiles = tileSize.sizeInTiles(height)

            return SpatialGridInstanceImpl(
                id = id,
                spatialGridTripleBufferView = SpatialGridTripleBufferView(
                    front = SpatialGridImpl(width, height, tileSize, glObjectFactory),
                    pending = SpatialGridImpl(width, height, tileSize, glObjectFactory),
                    back = SpatialGridImpl(width, height, tileSize, glObjectFactory)
                ),
                spatialGridDoubleBuffer = SpatialGridDoubleBuffer(
                    read = SpatialGridImpl(width, height, tileSize, glObjectFactory),
                    write = SpatialGridImpl(width, height, tileSize, glObjectFactory)
                ),
                inputDoubleBufferView = SpatialGridInputDoubleBufferView(
                    front = SpatialGridInputBufferImpl(tileSize, widthInTiles, heightInTiles, INPUT_BUFFER_CAPACITY),
                    back = SpatialGridInputBufferImpl(tileSize, widthInTiles, heightInTiles, INPUT_BUFFER_CAPACITY),
                ),
                inputBuffer = SpatialGridInputBufferImpl(tileSize, widthInTiles, heightInTiles, INPUT_BUFFER_CAPACITY),
                writeBuffer = glObjectFactory.createTextureWriteBuffer(width, height, Texture.Format.GL_RED_INTEGER),
                readBuffer = glObjectFactory.createTextureReadBuffer(width, height, Texture.Format.GL_RED_INTEGER)
            )
        }
    }

    override suspend fun release() {
        spatialGridTripleBufferView.release()
        spatialGridDoubleBuffer.release()
        writeBuffer.destroy()
        readBuffer.destroy()
    }

    fun setCellStateColorTable(table: CellStateColorTable) {
        this._cellStateColorTable = table
    }

}