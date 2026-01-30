package com.calmperson.simulation.impl.spatial_grid

import com.calmperson.api.gl.Gl3
import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.frame_buffer_object.FrameBufferObject
import com.calmperson.api.gl.geomenty.FullscreenQuad
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.api.gl.texture.Texture
import com.calmperson.simulation.api.tile.TileSize
import com.calmperson.simulation.impl.cell_state.CellStateRegistryImpl

public class SpatialGridImpl(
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

        private const val VERTEX_SHADER = """#version 300 es
        layout(location = 0) in vec2 aPos;
        out vec2 vUV;

        void main() {
            gl_Position = vec4(aPos, 0.0, 1.0);
        }
        """

        private const val COPY_TILE_FRAGMENT_SHADER = """#version 300 es    
        uniform lowp usampler2D u_values;
        
        uniform ivec2 u_offset;
     
        out uvec4 fragColor;

        void main() {
            ivec2 coord = ivec2(gl_FragCoord.xy) + u_offset;
            fragColor = texelFetch(u_values, coord, 0);
        }
        """

        private const val FILTER_TILE_FRAGMENT_SHADER = """#version 300 es    
        uniform lowp usampler2D u_tile;
        uniform lowp usampler2D u_filterMask;
        
        uniform uint u_emptyCellValue;
     
        out uvec4 fragColor;

        void main() {
            ivec2 coord = ivec2(gl_FragCoord.xy);
            
            uvec4 value = texelFetch(u_filterMask, coord, 0);
            
            if (value.r == u_emptyCellValue) {
                fragColor = texelFetch(u_tile, coord, 0);
            } else {
                fragColor = value;
            }
                       
        }
        """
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
        vertexShader = VERTEX_SHADER,
        fragmentShader = FILTER_TILE_FRAGMENT_SHADER
    )

    private val copyTileShaderProgram: ShaderProgram = glObjectAllocator.createShaderProgram(
        vertexShader = VERTEX_SHADER,
        fragmentShader = COPY_TILE_FRAGMENT_SHADER
    )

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
        filterTileShaderProgram.setUniform1ui(U_EMPTY_CELL_VALUE, CellStateRegistryImpl.EMPTY_CELL_STATE_ID)
        filterTileShaderProgram.setUniform1ui(U_EMPTY_CELL_VALUE, 255)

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