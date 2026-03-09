package com.calmperson.spatial_grid.impl.instance

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.api.gl.gl_object.texture.TextureReadBuffer
import com.calmperson.api.gl.gl_object.texture.TextureWriteBuffer
import com.calmperson.spatial_grid.api.SpatialGrid
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.cell_state_color_table.CellStateColorTableImpl
import com.calmperson.spatial_grid.impl.input_buffer.SpatialGridInputBufferImpl
import com.calmperson.spatial_grid.impl.input_buffer.SpatialGridInputTripleBuffer
import com.calmperson.triple_buffer.ThreadSafeTripleBuffer

internal class SpatialGridInstanceImpl(
    override val id: Long,
    override val tripleBuffer: ThreadSafeTripleBuffer<SpatialGrid, SpatialGridImpl>,
    override val inputTripleBuffer: SpatialGridInputTripleBuffer,
    override val cellStateColorTable: CellStateColorTableImpl,
    val writeBuffer: TextureWriteBuffer,
    val readBuffer: TextureReadBuffer,
) : SpatialGridInstance {

    companion object {
        fun create(
            id: Long, width: Int, height: Int, tileSize: TileSize,
            glObjectAllocator: GlObjectAllocator,
            cellStateColorTableContent: ByteArray? = null
        ): SpatialGridInstanceImpl {
            val widthInTiles = tileSize.sizeInTiles(width)
            val heightInTiles = tileSize.sizeInTiles(height)

            return SpatialGridInstanceImpl(
                id = id,
                tripleBuffer = SpatialGridTripleBuffer {
                    SpatialGridImpl(width, height, tileSize, glObjectAllocator)
                },
                inputTripleBuffer = SpatialGridInputTripleBuffer {
                    SpatialGridInputBufferImpl(tileSize, widthInTiles, heightInTiles, widthInTiles * heightInTiles)
                },
                cellStateColorTable = cellStateColorTableContent?.let { CellStateColorTableImpl(it) } ?: CellStateColorTableImpl(),
                writeBuffer = glObjectAllocator.createTextureWriteBuffer(width, height, Texture.Format.GL_RED_INTEGER),
                readBuffer = glObjectAllocator.createTextureReadBuffer(width, height, Texture.Format.GL_RED_INTEGER)
            )
        }
    }

    override fun release() {
        tripleBuffer.release()
        inputTripleBuffer.release()
        writeBuffer.destroy()
        readBuffer.destroy()
    }
}