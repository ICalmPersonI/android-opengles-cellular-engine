package com.calmperson.renderer.renderer.spatial_grid_input_buffer

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.gl_object.geomenty.UnitQuad
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.renderer.lookup_color_texture.LookupColorTexture
import com.calmperson.spatial_grid.api.SpatialGridInputBuffer
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlin.math.max
import kotlin.math.min

internal class SpatialGridInputBufferRendererImpl(
    private val texture: Texture,
    private val unitQuad: UnitQuad,
    private val shaderProgram: ShaderProgram,
) : SpatialGridInputBufferRenderer {

    private companion object {
        const val COLOR_INDICES_TEXTURE_BIND_INDEX = 1
        const val COLOR_LUT_TEXTURE_BIND_INDEX = 2

        const val U_PROJ_TRANS = "u_projTrans"
        const val U_COLOR_LUT_TEXTURE = "u_colorLutTexture"
        const val U_COLOR_INDICES_TEXTURE = "u_colorIndicesTexture"
        const val U_OFFSET = "u_offset"
        const val U_SIZE = "u_size"
    }

    override fun draw(
        visibleTilesBounds: IntArray, bounds: SpatialGridBounds,
        orthographicCamera: OrthographicCamera, inputBuffer: SpatialGridInputBuffer,
        lookupColorTexture: LookupColorTexture,
        tileSize: TileSize
    ) {
        if (inputBuffer.isEmpty()) return

        unitQuad.bind()
        shaderProgram.bind()

        val minTileX = max(visibleTilesBounds[0] - bounds.minX, 0)
        val maxTileX = min(visibleTilesBounds[1] - bounds.minX, bounds.width - 1)
        val minTileY = max(visibleTilesBounds[2] - bounds.minY, 0)
        val maxTileY = min(visibleTilesBounds[3] - bounds.minY, bounds.height - 1)

        lookupColorTexture.bind(COLOR_LUT_TEXTURE_BIND_INDEX)
        texture.bind(COLOR_INDICES_TEXTURE_BIND_INDEX)

        shaderProgram.setUniformProjectMat(U_PROJ_TRANS, orthographicCamera)
        shaderProgram.setUniform1i(U_COLOR_INDICES_TEXTURE, COLOR_INDICES_TEXTURE_BIND_INDEX)
        shaderProgram.setUniform1i(U_COLOR_LUT_TEXTURE, COLOR_LUT_TEXTURE_BIND_INDEX)

        var tileX = minTileX
        while (tileX <= maxTileX) {

            var tileY = minTileY
            while (tileY <= maxTileY) {
                val tile = inputBuffer.getTile(tileX, tileY)

                if (tile != null) {
                    texture.write(0, 0, tileSize.size, tileSize.size, tile)

                    val xOffset = (bounds.minX + tileX) * tileSize.size
                    val yOffset = (bounds.minY + tileY) * tileSize.size
                    shaderProgram.setUniform2f(U_OFFSET, xOffset.toFloat(), yOffset.toFloat())
                    shaderProgram.setUniform2f(U_SIZE, tileSize.size.toFloat(), tileSize.size.toFloat())
                    unitQuad.draw()
                }
                tileY++
            }
            tileX++

        }

    }

    override fun release(): Array<GlObject> = arrayOf(unitQuad, texture, shaderProgram)

}