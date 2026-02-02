package com.calmperson.impl.gl.text_builder

import com.calmperson.api.gl.text_builder.TextBuilder
import com.calmperson.api.gl.texture.Texture

class TextBuilderImpl : TextBuilder {

    companion object {
        init {
            System.loadLibrary("gl")
        }
    }

    override val handle: Long = create()

    override suspend fun bind() { }

    override suspend fun build(str: String, texture: Texture) {
        build(handle, str, texture.handle)
    }

    override suspend fun destroy() {
        destroy(handle)
    }

    private external fun create(): Long
    private external fun build(handle: Long, str: String, textureHandle: Long)
    private external fun destroy(handle: Long)

}