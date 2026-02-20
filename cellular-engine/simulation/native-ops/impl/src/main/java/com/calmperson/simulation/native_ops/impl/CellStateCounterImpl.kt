package com.calmperson.simulation.native_ops.impl

import com.calmperson.simulation.native_ops.api.CellStateCounter
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl


class CellStateCounterImpl : CellStateCounter {

    companion object {
        init {
            System.loadLibrary("simulation_native_ops")
        }
    }

    override fun count(readBufferData: Uint8Buffer, textureWidth: Int, textureHeight: Int, cellStateNumber: Int): IntArray {
        if (readBufferData !is Uint8BufferImpl) return intArrayOf()
        return count(readBufferData.handle, textureWidth, textureHeight, cellStateNumber)
    }

    private external fun count(dataPrt: Long, textureWidth: Int, textureHeight: Int, cellStateNumber: Int): IntArray

}