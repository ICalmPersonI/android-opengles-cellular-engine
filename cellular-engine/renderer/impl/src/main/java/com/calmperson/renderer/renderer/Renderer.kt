package com.calmperson.renderer.renderer

import com.calmperson.api.gl.gl_object.GlObject

internal interface Renderer {
    fun release(): Array<GlObject>
}