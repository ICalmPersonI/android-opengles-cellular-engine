package com.calmperson.metrics.impl

import com.calmperson.metrics.api.CellStateCounter
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl


class CellStateCounterImpl : CellStateCounter {

    init {
        System.loadLibrary("metrics")
    }

    override fun Uint8Buffer.count(): IntArray {
        if (this !is Uint8BufferImpl) {
            throw IllegalStateException("Type mismatch. Required internal type: ${Uint8BufferImpl::class.simpleName}, actual: ${this::class.qualifiedName}")
        }
        return count(this.getHandle(), this.size)
    }

    private external fun count(bufferHandle: Long, bufferSize: Int): IntArray

}