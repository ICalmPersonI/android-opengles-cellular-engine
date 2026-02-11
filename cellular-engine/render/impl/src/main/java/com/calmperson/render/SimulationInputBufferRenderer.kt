package com.calmperson.render

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.geomenty.UnitQuad
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.api.gl.texture.Texture
import com.calmperson.layout.api.SimulationBounds
import com.calmperson.simulation.api.spatial_grid.input_buffer.SpatialGridInputBuffer
import com.calmperson.simulation.api.tile.TileSize
import java.lang.Integer.max
import java.lang.Integer.min

internal class SimulationInputBufferRenderer(
    private val texture: Texture,
    private val unitQuad: UnitQuad,
    private val shaderProgram: ShaderProgram,
) : Renderer {

    private companion object {
        const val COLOR_INDICES_TEXTURE_BIND_INDEX = 1
        const val COLOR_LUT_TEXTURE_BIND_INDEX = 2

        const val U_PROJ_TRANS = "u_projTrans"
        const val U_COLOR_LUT_TEXTURE = "u_colorLutTexture"
        const val U_COLOR_INDICES_TEXTURE = "u_colorIndicesTexture"
        const val U_OFFSET = "u_offset"
        const val U_SIZE = "u_size"
    }

    suspend fun draw(
        visibleTilesBounds: IntArray, bounds: SimulationBounds,
        orthographicCamera: OrthographicCamera, inputBuffer: SpatialGridInputBuffer,
        lookupColorTexture: LookupColorTexture,
        tileSize: TileSize
    ) {
        if (inputBuffer.isEmpty()) return

        unitQuad.bind()
        shaderProgram.bind()

        val minTileX  = max(visibleTilesBounds[0] - bounds.left, 0)
        val maxTileX  = min(visibleTilesBounds[1] - bounds.left, bounds.width - 1)
        val minTileY  = max(visibleTilesBounds[2] - bounds.bottom, 0)
        val maxTileY  = min(visibleTilesBounds[3] - bounds.bottom, bounds.height - 1)

        lookupColorTexture.bind(COLOR_LUT_TEXTURE_BIND_INDEX)
        texture.bind(COLOR_INDICES_TEXTURE_BIND_INDEX)

        shaderProgram.setUniformProjectMat(U_PROJ_TRANS, orthographicCamera)
        shaderProgram.setUniform1i(U_COLOR_INDICES_TEXTURE, COLOR_INDICES_TEXTURE_BIND_INDEX)
        shaderProgram.setUniform1i(U_COLOR_LUT_TEXTURE, COLOR_LUT_TEXTURE_BIND_INDEX)

        for (tileX in minTileX..maxTileX) {
            for (tileY in minTileY..maxTileY) {
                val tile = inputBuffer.getTile(tileX, tileY)
                if (tile == null) continue

                texture.write(0, 0, tileSize.size, tileSize.size, tile)

                val xOffset = (bounds.left + tileX) * tileSize.size
                val yOffset = (bounds.bottom + tileY) * tileSize.size
                shaderProgram.setUniform2f(U_OFFSET, xOffset.toFloat(), yOffset.toFloat())
                shaderProgram.setUniform2f(U_SIZE, tileSize.size.toFloat(), tileSize.size.toFloat())
                unitQuad.draw()
            }
        }
    }

    override suspend fun dispose() {
        unitQuad.destroy()
        shaderProgram.destroy()
        texture.destroy()
    }
}