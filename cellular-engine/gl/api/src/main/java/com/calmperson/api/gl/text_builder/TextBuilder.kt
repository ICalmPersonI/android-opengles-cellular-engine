package com.calmperson.api.gl.text_builder

import com.calmperson.api.gl.GlObject
import com.calmperson.api.gl.texture.Texture

interface TextBuilder : GlObject {
    companion object {
        public const val CHAR_HEIGHT = 16
        public const val CHAR_WIDTH = 16
    }
    suspend fun build(str: String, texture: Texture)
}