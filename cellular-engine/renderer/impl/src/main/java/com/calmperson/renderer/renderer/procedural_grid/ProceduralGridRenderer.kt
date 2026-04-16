package com.calmperson.renderer.renderer.procedural_grid

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.color.Color
import com.calmperson.renderer.renderer.Renderer

internal interface ProceduralGridRenderer : Renderer {
    fun draw(orthographicCamera: OrthographicCamera, lineColor: Color, tileSize: Int)
}