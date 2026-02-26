package com.calmperson.spatial_grid.impl.instance

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.api.gl.texture.Texture
import com.calmperson.spatial_grid.api.cell_state_color_table.CellStateColorTable
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.utils.Utils.readResourceFile

internal class SpatialGridImpl(
    override val width: Int,
    override val height: Int,
    override val tileSize: TileSize,
    private val glObjectAllocator: GlObjectAllocator,
) : MutableSpatialGrid {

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

    override fun getSrcTextureHandle(): Long {
        return texture.handle
    }

    override suspend fun bind() {
        texture.bind()
    }

    override suspend fun bind(index: Int) {
        texture.bind(index)
    }

    override suspend fun attach(fbo: FrameBufferObject) {
        fbo.attachTexture(texture.handle)
    }

    override suspend fun dispose() {
        texture.destroy()
        filterMask.destroy()
        tile.destroy()
        filteredTile.destroy()
    }

    override suspend fun put(xOffset: Int, yOffset: Int, buffer: ByteArray) {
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

    fun copy(): SpatialGridImpl {
        return SpatialGridImpl(width, height, tileSize, glObjectAllocator)
    }

    private suspend fun copyTile(xOffset: Int, yOffset: Int) {
        tile.bind()
        fbo.attachTexture(tile.handle)

        texture.bind()
        copyTileShaderProgram.bind()
        copyTileShaderProgram.setUniform1i(U_VALUES, 0)
        copyTileShaderProgram.setUniform2i(U_OFFSET, xOffset, yOffset)

        gl3.glViewport(0f, 0f, tileSize.size.toFloat(), tileSize.size.toFloat())
        fullscreenQuad.draw()
    }

    private suspend fun filterTile() {
        filteredTile.bind()
        fbo.attachTexture(filteredTile.handle)

        tile.bind(0)
        filterMask.bind(1)
        filterTileShaderProgram.bind()
        filterTileShaderProgram.setUniform1i(U_TILE, 0)
        filterTileShaderProgram.setUniform1i(U_FILTER_MASK, 1)
        filterTileShaderProgram.setUniform1ui(U_EMPTY_CELL_VALUE, CellStateColorTable.EMPTY_CELL_COLOR_ID)

        gl3.glViewport(0f, 0f, tileSize.size.toFloat(), tileSize.size.toFloat())
        fullscreenQuad.draw()
    }

    private suspend fun applyFilteredTile(xOffset: Int, yOffset: Int) {
        filteredTile.bind()
        fbo.attachTexture(filteredTile.handle)

        texture.bind()
        fbo.copy(0, 0, xOffset, yOffset, tileSize.size, tileSize.size)
    }


}