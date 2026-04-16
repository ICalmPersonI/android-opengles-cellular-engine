package com.calmperson.renderer.lookup_color_texture

import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.gl_object.texture.Texture
import java.nio.ByteBuffer
import java.nio.ByteOrder

internal class LookupColorTextureImpl(
    private val texture: Texture
) : LookupColorTexture {

    private companion object {
        const val RGBA_SIZE = 4
    }

    private val colorBuffer = ByteBuffer.allocateDirect(texture.width * RGBA_SIZE).order(ByteOrder.nativeOrder())
    private val rgba = byteArrayOf(0, 0, 0, 0)

    override fun update(colors: Array<Color>) {
        colorBuffer.clear()
        for (color in colors) {
            rgba[0] = (color.r * 255).toInt().toByte()
            rgba[1] = (color.g * 255).toInt().toByte()
            rgba[2] = (color.b * 255).toInt().toByte()
            rgba[3] = (color.a * 255).toInt().toByte()
            colorBuffer.put(rgba)
        }

        colorBuffer.flip()
        texture.bind()
        texture.write(0, 0, texture.width, texture.height, colorBuffer)
    }


    override fun bind(index: Int) {
        texture.bind(index)
    }

    override fun destroy() {
        texture.destroy()
    }
}