package com.calmperson.simulation.native_ops.impl

import com.calmperson.api.gl.texture.TextureReadBuffer
import com.calmperson.simulation.native_ops.api.CellStateCounter


class CellStateCounterImpl : CellStateCounter {

    companion object {
        init {
            System.loadLibrary("simulation_native_ops")
        }
    }

    override fun count(readBufferData: TextureReadBuffer.TextureReadBufferData, textureWidth: Int, textureHeight: Int, cellStateNumber: Int): IntArray {
        return count(readBufferData.ptr, textureWidth, textureHeight, cellStateNumber)
    }

    private external fun count(dataPrt: Long, textureWidth: Int, textureHeight: Int, cellStateNumber: Int): IntArray

}