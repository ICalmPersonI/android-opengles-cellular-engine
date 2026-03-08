package com.calmperson.render.renderer.text

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.render.renderer.Renderer

internal interface TextRenderer : Renderer {
    fun bind()
    fun draw(text: String, x: Float, y: Float, scale: Float, orthographicCamera: OrthographicCamera, color: Color)
}