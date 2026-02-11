package com.calmperson.render

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.geomenty.UnitQuad
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.layout.api.SimulationBounds
import com.calmperson.simulation.api.spatial_grid.SpatialGrid

internal class SimulationRenderer(
    private val unitQuad: UnitQuad,
    private val shaderProgram: ShaderProgram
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
        bounds: SimulationBounds, spatialGrid: SpatialGrid, orthographicCamera: OrthographicCamera,
        lookupColorTexture: LookupColorTexture,
        tileSize: Int
    ) {
        lookupColorTexture.bind(COLOR_LUT_TEXTURE_BIND_INDEX)

        shaderProgram.bind()
        shaderProgram.setUniformProjectMat(U_PROJ_TRANS, orthographicCamera)
        shaderProgram.setUniform1i(U_COLOR_INDICES_TEXTURE, COLOR_INDICES_TEXTURE_BIND_INDEX)
        shaderProgram.setUniform1i(U_COLOR_LUT_TEXTURE, COLOR_LUT_TEXTURE_BIND_INDEX)

        spatialGrid.bind(COLOR_INDICES_TEXTURE_BIND_INDEX)

        val xOffset = (bounds.left * tileSize).toFloat()
        val yOffset = (bounds.bottom * tileSize).toFloat()
        val width = (bounds.width * tileSize).toFloat()
        val height = (bounds.height * tileSize).toFloat()
        shaderProgram.setUniform2f(U_OFFSET, xOffset, yOffset)
        shaderProgram.setUniform2f(U_SIZE, width, height)

        unitQuad.bind()
        unitQuad.draw()
    }

    override suspend fun dispose() {
        shaderProgram.destroy()
        unitQuad.destroy()
    }

}