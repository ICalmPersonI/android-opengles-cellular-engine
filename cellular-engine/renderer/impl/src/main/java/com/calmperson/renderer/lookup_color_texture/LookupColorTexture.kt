package com.calmperson.renderer.lookup_color_texture

import com.calmperson.api.gl.color.Color

internal interface LookupColorTexture {

    fun update(colors: List<Color>)
    fun bind(index: Int)

    fun destroy()
}