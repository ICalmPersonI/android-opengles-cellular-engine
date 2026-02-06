package com.calmperson.render

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.geomenty.UnitQuad
import com.calmperson.api.gl.shader_program.ShaderProgram
import com.calmperson.api.gl.texture.Texture
import com.calmperson.render.api.TextBuilder

class TextRenderer(
    private val unitQuad: UnitQuad,
    private val shaderProgram: ShaderProgram,
    private val textBuilder: TextBuilder,
    private val texture: Texture
) : Renderer {

    private companion object {
        const val U_PROJ_TRANS = "u_projTrans"
        const val U_VALUES = "u_values"
        const val U_OFFSET = "u_offset"
        const val U_SIZE = "u_size"
        const val U_TEXT_COLOR = "u_textColor"
        const val U_TEXT_LEN = "u_textLen"
        const val U_SCALE = "u_scale"
    }

    public suspend fun bind() {
        shaderProgram.bind()
        unitQuad.bind()
        texture.bind()
    }

    public suspend fun draw(text: String, x: Float, y: Float, scale: Float, orthographicCamera: OrthographicCamera, color: Color) {
        val textLen = TextBuilder.Companion.CHAR_WIDTH * text.length

        shaderProgram.setUniformProjectMat(U_PROJ_TRANS, orthographicCamera)
        shaderProgram.setUniform2f(U_SIZE, texture.width.toFloat(), texture.height.toFloat())
        shaderProgram.setUniform2f(U_OFFSET, x, y)
        shaderProgram.setUniform4f(U_TEXT_COLOR, color.r, color.g, color.b, color.a)
        shaderProgram.setUniform1f(U_TEXT_LEN, textLen.toFloat())
        shaderProgram.setUniform1f(U_SCALE, scale)

        shaderProgram.setUniform1i(U_VALUES, 0)

        val textBufferPtr = textBuilder.build(text)
        texture.write(0, 0, textLen, texture.height, textBufferPtr)
        textBuilder.delete(textBufferPtr)

        unitQuad.draw()
    }

    override suspend fun dispose() {
        unitQuad.destroy()
        shaderProgram.destroy()
    }

}