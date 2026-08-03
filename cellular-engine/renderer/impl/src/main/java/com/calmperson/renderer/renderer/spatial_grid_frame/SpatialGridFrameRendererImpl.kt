package com.calmperson.renderer.renderer.spatial_grid_frame

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.gl_object.geomenty.RectFrame
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.layout.api.SpatialGridBounds
import kotlin.math.min

internal class SpatialGridFrameRendererImpl(
    private val rectFrame: RectFrame,
    private val shaderProgram: ShaderProgram
) : SpatialGridFrameRenderer {

    private companion object {
        const val LINE_COLOR_ALPHA = 0.4f
        const val MIN_LINE_THICKNESS = 0.1f

        const val U_PROJ_TRANS = "u_projTrans"
        const val U_LINE_THICKNESS = "u_lineThickness"
        const val U_LINE_COLOR = "u_lineColor"
        const val U_OFFSET = "u_offset"
        const val U_SIZE = "u_size"
    }

    private val color = Color(0f, 0f, 0f, 0f)

    override fun draw(bounds: SpatialGridBounds, orthographicCamera: OrthographicCamera, lineColor: Color, tileSize: Int) {
        val lineThickness = min(
            orthographicCamera.getZoom() / orthographicCamera.getMaxZoom(),
            MIN_LINE_THICKNESS
        )


        color.set(lineColor.r, lineColor.g, lineColor.b, LINE_COLOR_ALPHA)

        shaderProgram.bind()
        shaderProgram.setUniformProjectMat(U_PROJ_TRANS, orthographicCamera)
        shaderProgram.setUniform1f(U_LINE_THICKNESS, lineThickness)
        shaderProgram.setUniform4f(U_LINE_COLOR, color.r, color.g, color.b, color.a)

        val xOffset = (bounds.minX * tileSize).toFloat()
        val yOffset = (bounds.minY * tileSize).toFloat()
        val width = (bounds.width * tileSize).toFloat()
        val height = (bounds.height * tileSize).toFloat()
        shaderProgram.setUniform2f(U_OFFSET, xOffset, yOffset)
        shaderProgram.setUniform2f(U_SIZE, width, height)

        rectFrame.bind()
        rectFrame.draw()
    }

    override fun release(): Array<GlObject> = arrayOf(rectFrame, shaderProgram)

}