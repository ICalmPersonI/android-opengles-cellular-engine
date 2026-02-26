package com.calmperson.simulation.statistics.impl

import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl

internal object CellStateCounter {

    init {
        System.loadLibrary("statistics")
    }

    internal fun Uint8Buffer.count(): IntArray? {
        if (this !is Uint8BufferImpl) return null
        return count(this.handle, this.size)
    }

    private external fun count(bufferHandle: Long, bufferSize: Int): IntArray

}