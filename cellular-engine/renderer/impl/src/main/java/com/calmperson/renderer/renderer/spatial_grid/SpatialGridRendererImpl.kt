package com.calmperson.renderer.renderer.spatial_grid

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.gl_object.geomenty.UnitQuad
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.renderer.lookup_color_texture.LookupColorTexture
import com.calmperson.spatial_grid.api.SpatialGrid
import com.calmperson.spatial_grid.api.SpatialGridBounds

internal class SpatialGridRendererImpl(
    private val unitQuad: UnitQuad,
    private val shaderProgram: ShaderProgram
) : SpatialGridRenderer {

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
        bounds: SpatialGridBounds,
        spatialGrid: SpatialGrid,
        orthographicCamera: OrthographicCamera,
        lookupColorTexture: LookupColorTexture,
        tileSize: Int
    ) {
        lookupColorTexture.bind(COLOR_LUT_TEXTURE_BIND_INDEX)

        shaderProgram.bind()
        shaderProgram.setUniformProjectMat(U_PROJ_TRANS, orthographicCamera)
        shaderProgram.setUniform1i(U_COLOR_INDICES_TEXTURE, COLOR_INDICES_TEXTURE_BIND_INDEX)
        shaderProgram.setUniform1i(U_COLOR_LUT_TEXTURE, COLOR_LUT_TEXTURE_BIND_INDEX)

        spatialGrid.bind(COLOR_INDICES_TEXTURE_BIND_INDEX)

        val xOffset = (bounds.minTileX * tileSize).toFloat()
        val yOffset = (bounds.minTileY * tileSize).toFloat()
        val width = (bounds.widthInTiles * tileSize).toFloat()
        val height = (bounds.heightInTiles * tileSize).toFloat()

        shaderProgram.setUniform2f(U_OFFSET, xOffset, yOffset)
        shaderProgram.setUniform2f(U_SIZE, width, height)

        unitQuad.bind()
        unitQuad.draw()
    }

    override fun release(): Array<GlObject> = arrayOf(unitQuad, shaderProgram)

}