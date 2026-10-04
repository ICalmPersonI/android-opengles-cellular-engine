package com.calmperson.renderer.renderer.spatial_grid_frame

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.gl_object.geomenty.RectFrame
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.spatial_grid.api.SpatialGridBounds

internal class SpatialGridFrameRendererImpl(
    private val rectFrame: RectFrame,
    private val shaderProgram: ShaderProgram
) : SpatialGridFrameRenderer {

    private companion object {
        const val LINE_THICKNESS = 8f
        const val LINE_COLOR_ALPHA = 1f

        const val U_PROJ_TRANS = "u_projTrans"
        const val U_LINE_THICKNESS = "u_lineThickness"
        const val U_LINE_COLOR = "u_lineColor"
        const val U_OFFSET = "u_offset"
        const val U_SIZE = "u_size"
    }

    override fun draw(bounds: SpatialGridBounds, orthographicCamera: OrthographicCamera, lineColor: Color, tileSize: Int) {
        shaderProgram.bind()
        shaderProgram.setUniformProjectMat(U_PROJ_TRANS, orthographicCamera)
        shaderProgram.setUniform1f(U_LINE_THICKNESS, LINE_THICKNESS)
        shaderProgram.setUniform4f(U_LINE_COLOR, lineColor.r, lineColor.g, lineColor.b, LINE_COLOR_ALPHA)

        val xOffset = (bounds.minTileX * tileSize).toFloat() - LINE_THICKNESS
        val yOffset = (bounds.minTileY * tileSize).toFloat() - LINE_THICKNESS
        val width = (bounds.widthInTiles * tileSize).toFloat() + (LINE_THICKNESS + LINE_THICKNESS)
        val height = (bounds.heightInTiles * tileSize).toFloat() + (LINE_THICKNESS + LINE_THICKNESS)
        shaderProgram.setUniform2f(U_OFFSET, xOffset, yOffset)
        shaderProgram.setUniform2f(U_SIZE, width, height)

        rectFrame.bind()
        rectFrame.draw()
    }

    override fun release(): Array<GlObject> = arrayOf(rectFrame, shaderProgram)

}