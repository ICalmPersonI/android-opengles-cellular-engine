package com.calmperson.renderer.renderer.text

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.renderer.renderer.Renderer

internal interface TextRenderer : Renderer {
    fun bind()
    fun draw(text: CharSequence, x: Float, y: Float, scale: Float, orthographicCamera: OrthographicCamera, color: Color)
}