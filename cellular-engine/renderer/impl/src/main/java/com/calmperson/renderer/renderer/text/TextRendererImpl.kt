package com.calmperson.renderer.renderer.text

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.gl_object.geomenty.UnitQuad
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.renderer.native_ops.api.TextBuilder

internal class TextRendererImpl(
    private val unitQuad: UnitQuad,
    private val shaderProgram: ShaderProgram,
    private val textBuilder: TextBuilder,
    private val texture: Texture
) : TextRenderer {

    private companion object {
        const val U_PROJ_TRANS = "u_projTrans"
        const val U_VALUES = "u_values"
        const val U_OFFSET = "u_offset"
        const val U_SIZE = "u_size"
        const val U_TEXT_COLOR = "u_textColor"
        const val U_TEXT_LEN = "u_textLen"
        const val U_SCALE = "u_scale"
    }

    override fun bind() {
        shaderProgram.bind()
        unitQuad.bind()
        texture.bind()
    }

    override fun draw(text: String, x: Float, y: Float, scale: Float, orthographicCamera: OrthographicCamera, color: Color) {
        val textLen = TextBuilder.CHAR_WIDTH * text.length

        shaderProgram.setUniformProjectMat(U_PROJ_TRANS, orthographicCamera)
        shaderProgram.setUniform2f(U_SIZE, texture.width.toFloat(), texture.height.toFloat())
        shaderProgram.setUniform2f(U_OFFSET, x, y)
        shaderProgram.setUniform4f(U_TEXT_COLOR, color.r, color.g, color.b, color.a)
        shaderProgram.setUniform1f(U_TEXT_LEN, textLen.toFloat())
        shaderProgram.setUniform1f(U_SCALE, scale)

        shaderProgram.setUniform1i(U_VALUES, 0)

        val buffer = textBuilder.build(text)
        texture.write(0, 0, textLen, texture.height, buffer)
        buffer.destroy()

        unitQuad.draw()
    }

    override fun release(): Array<GlObject> = arrayOf(unitQuad, shaderProgram)

}