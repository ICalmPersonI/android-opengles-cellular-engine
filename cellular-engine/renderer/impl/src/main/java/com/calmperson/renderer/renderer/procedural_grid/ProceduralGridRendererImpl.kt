package com.calmperson.renderer.renderer.procedural_grid

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.gl_object.geomenty.FullscreenQuad
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram

internal class ProceduralGridRendererImpl(
    private val fullScreenQuad: FullscreenQuad,
    private val shaderProgram: ShaderProgram
) : ProceduralGridRenderer {

    private companion object {
        const val U_PROJ_TRANS = "u_projTrans"
        const val U_VIEW_PORT = "u_viewport"
        const val U_CELL_SIZE = "u_cellSize"
        const val U_LINE_THICKNESS = "u_lineThickness"
        const val U_CAMERA_ZOOM = "u_cameraZoom"
        const val U_CAMERA_OFFSET = "u_cameraOffset"
        const val U_LINE_COLOR = "u_lineColor"
    }

    override fun draw(orthographicCamera: OrthographicCamera, lineColor: Color, tileSize: Int) {
        val zoom = orthographicCamera.getZoom()
        val cellSize = if (zoom <= 0.1f) 1.0f else if (zoom > 0.1f && zoom < 0.8f) tileSize.toFloat() else 0f
        val lineThickness = if (zoom <= 0.1f) 0.1f else if (zoom > 0.1f && zoom < 0.8f) 1.0f else 0f

        if (cellSize == 0.0f) return

        shaderProgram.bind()
        shaderProgram.setUniformProjectMat(U_PROJ_TRANS, orthographicCamera)
        shaderProgram.setUniform2f(U_VIEW_PORT, orthographicCamera.getViewportWidth(), orthographicCamera.getViewportHeight())
        shaderProgram.setUniform1f(U_CELL_SIZE, cellSize)
        shaderProgram.setUniform1f(U_LINE_THICKNESS, lineThickness)
        shaderProgram.setUniform1f(U_CAMERA_ZOOM, zoom)
        shaderProgram.setUniform2f(U_CAMERA_OFFSET, orthographicCamera.getPositionX(), orthographicCamera.getPositionY())
        shaderProgram.setUniform4f(U_LINE_COLOR, lineColor.r, lineColor.g, lineColor.b, lineColor.a)

        fullScreenQuad.bind()
        fullScreenQuad.draw()
    }

    override fun release(): Array<GlObject> = arrayOf(fullScreenQuad, shaderProgram)

}