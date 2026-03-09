package com.calmperson.spatial_grid.impl.instance

import com.calmperson.api.gl.gl_object.Gl3
import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.gl_object.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.spatial_grid.api.SpatialGrid
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.utils.Utils.readResourceFile

internal class SpatialGridImpl(
    override val width: Int,
    override val height: Int,
    override val tileSize: TileSize,
    glObjectAllocator: GlObjectAllocator,
) : SpatialGrid {

    companion object {
        private const val U_VALUES = "u_values"
        private const val U_OFFSET = "u_offset"
        private const val U_TILE = "u_tile"
        private const val U_FILTER_MASK = "u_filterMask"
        private const val U_EMPTY_CELL_VALUE = "u_emptyCellValue"
    }

    private val fbo: FrameBufferObject = glObjectAllocator.createFrameBufferObject()
    private val fullscreenQuad: FullscreenQuad = glObjectAllocator.createFullScreenQuad()
    private val gl3: Gl3 = glObjectAllocator.getGl3Object()


    private var texture: Texture = glObjectAllocator.createTexture(
        width, height,
        Texture.InternalFormat.GL_R8UI, Texture.Format.GL_RED_INTEGER
    )

    private val tile: Texture = glObjectAllocator.createTexture(
        tileSize.size, tileSize.size,
        Texture.InternalFormat.GL_R8UI, Texture.Format.GL_RED_INTEGER
    )

    private val filterMask: Texture =  glObjectAllocator.createTexture(
    tileSize.size, tileSize.size,
    Texture.InternalFormat.GL_R8UI, Texture.Format.GL_RED_INTEGER
    )

    private val filteredTile: Texture =  glObjectAllocator.createTexture(
        tileSize.size, tileSize.size,
        Texture.InternalFormat.GL_R8UI, Texture.Format.GL_RED_INTEGER
    )


    private val filterTileShaderProgram: ShaderProgram = glObjectAllocator.createShaderProgram(
        vertexShader = readResourceFile("/shaders/base_vertex.glsl"),
        fragmentShader = readResourceFile("/shaders/spatial_grid/filter_tile_fragment.glsl"),
    )

    private val copyTileShaderProgram: ShaderProgram = glObjectAllocator.createShaderProgram(
        vertexShader = readResourceFile("/shaders/base_vertex.glsl"),
        fragmentShader = readResourceFile("/shaders/spatial_grid/copy_tile_fragment.glsl"),
    )

    override fun bind() {
        texture.bind()
    }

    override fun bind(index: Int) {
        texture.bind(index)
    }

    override fun attach(fbo: FrameBufferObject) {
        fbo.attachTexture(texture)
    }

    override fun release() {
        texture.destroy()
        filterMask.destroy()
        tile.destroy()
        filteredTile.destroy()
    }

    fun put(xOffset: Int, yOffset: Int, buffer: ByteArray) {
        filterMask.bind()
        filterMask.write(0, 0, tileSize.size, tileSize.size, buffer)

        fullscreenQuad.bind()
        fbo.bind()

        copyTile(xOffset, yOffset)
        filterTile()
        applyFilteredTile(xOffset, yOffset)
    }

    fun swap(with: SpatialGridImpl) {
        val temp = texture
        texture = with.texture
        with.texture = temp
    }

    private fun copyTile(xOffset: Int, yOffset: Int) {
        tile.bind()
        fbo.attachTexture(tile)

        texture.bind()
        copyTileShaderProgram.bind()
        copyTileShaderProgram.setUniform1i(U_VALUES, 0)
        copyTileShaderProgram.setUniform2i(U_OFFSET, xOffset, yOffset)

        gl3.glViewport(0f, 0f, tileSize.size.toFloat(), tileSize.size.toFloat())
        fullscreenQuad.draw()
    }

    private fun filterTile() {
        filteredTile.bind()
        fbo.attachTexture(filteredTile)

        tile.bind(0)
        filterMask.bind(1)
        filterTileShaderProgram.bind()
        filterTileShaderProgram.setUniform1i(U_TILE, 0)
        filterTileShaderProgram.setUniform1i(U_FILTER_MASK, 1)
        filterTileShaderProgram.setUniform1ui(U_EMPTY_CELL_VALUE, CellStateColorTable.EMPTY_CELL_COLOR_ID.toInt())

        gl3.glViewport(0f, 0f, tileSize.size.toFloat(), tileSize.size.toFloat())
        fullscreenQuad.draw()
    }

    private fun applyFilteredTile(xOffset: Int, yOffset: Int) {
        filteredTile.bind()
        fbo.attachTexture(filteredTile)

        texture.bind()
        fbo.copy(0, 0, xOffset, yOffset, tileSize.size, tileSize.size)
    }


}