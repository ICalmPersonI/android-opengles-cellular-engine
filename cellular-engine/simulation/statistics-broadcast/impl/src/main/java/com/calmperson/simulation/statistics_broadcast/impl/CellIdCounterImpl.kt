package com.calmperson.simulation.statistics_broadcast.impl

import com.calmperson.simulation.statistics_broadcast.api.CellIdCounter
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl

class CellIdCounterImpl : CellIdCounter {

    companion object {
        init {
            System.loadLibrary("statistics_broadcast")
        }
    }

    override fun count(readBufferData: Uint8Buffer): IntArray {
        if (readBufferData !is Uint8BufferImpl) return intArrayOf()
        return count(readBufferData.handle, readBufferData.size)
    }

    private external fun count(bufferHandle: Long, bufferSize: Int): IntArray

}