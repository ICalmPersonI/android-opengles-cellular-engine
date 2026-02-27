package com.calmperson.cell_state_counter.impl

import com.calmperson.cell_state_counter.api.CellStateCounter
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl


class CellStateCounterImpl : CellStateCounter {

    init {
        System.loadLibrary("cell_state_counter")
    }

    override fun Uint8Buffer.count(): IntArray? {
        if (this !is Uint8BufferImpl) return null
        return count(this.handle, this.size)
    }

    private external fun count(bufferHandle: Long, bufferSize: Int): IntArray

}