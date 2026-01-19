package com.calmperson.render

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.geomenty.UnitQuad
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.api.gl.texture.Texture
import com.calmperson.layout.api.SimulationBounds
import com.calmperson.simulation.api.grid.SpatialGrid
import java.nio.ByteBuffer
import java.nio.ByteOrder

class SimulationRenderer(
    private val colorLookupTexture: Texture,
    private val unitQuad: UnitQuad,
    private val shaderProgram: ShaderProgram
) {

    private companion object {
        const val RGBA_SIZE = 4

        const val COLOR_INDICES_TEXTURE_BIND_INDEX = 1
        const val COLOR_LUT_TEXTURE_BIND_INDEX = 2

        const val U_PROJ_TRANS = "u_projTrans"
        const val U_COLOR_LUT_TEXTURE = "u_colorLutTexture"
        const val U_COLOR_INDICES_TEXTURE = "u_colorIndicesTexture"
        const val U_OFFSET = "u_offset"
        const val U_SIZE = "u_size"
    }

    private val colorBuffer = ByteBuffer.allocateDirect(colorLookupTexture.width * RGBA_SIZE).order(ByteOrder.nativeOrder())
    private val rgba = byteArrayOf(0, 0, 0, 0)

    public suspend fun updateColorLookupTexture(colors: Array<Color>) {
        colorBuffer.clear()
        for (color in colors) {
            rgba[0] = (color.r * 255).toInt().toByte()
            rgba[1] = (color.g * 255).toInt().toByte()
            rgba[2] = (color.b * 255).toInt().toByte()
            rgba[3] = (color.a * 255).toInt().toByte()
            colorBuffer.put(rgba)
        }

        colorBuffer.flip()
        colorLookupTexture.bind()
        colorLookupTexture.write(0, 0, colorLookupTexture.width, colorLookupTexture.height, colorBuffer)
    }

    public suspend fun draw(
        bounds: SimulationBounds, spatialGrid: SpatialGrid, orthographicCamera: OrthographicCamera,
        tileSize: Int
    ) {
        colorLookupTexture.bind(COLOR_LUT_TEXTURE_BIND_INDEX)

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

    public suspend fun destroy() {
        shaderProgram.destroy()
        unitQuad.destroy()
        colorLookupTexture.destroy()
    }
}