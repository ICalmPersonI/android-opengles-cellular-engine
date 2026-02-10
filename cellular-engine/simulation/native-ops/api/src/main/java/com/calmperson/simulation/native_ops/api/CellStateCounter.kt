package com.calmperson.simulation.native_ops.api

import com.calmperson.api.gl.texture.TextureReadBuffer

interface CellStateCounter {
    fun count(readBufferData: TextureReadBuffer.TextureReadBufferData, textureWidth: Int, textureHeight: Int, cellStateNumber: Int): IntArray
}