package com.calmperson.uint8_buffer.impl

import com.calmperson.uint8_buffer.api.Uint8Buffer

class Uint8BufferImpl : Uint8Buffer {

    companion object {
        init {
            System.loadLibrary("uint8-buffer")
        }

        private val USE_AFTER_FREE_EXCEPTION = IllegalStateException("Uint8Buffer has been destroyed, disposed, or not initialized.")
    }

    val handle: Long
        get() = _handle
    private var _handle: Long

    val size: Int

    constructor(byteArray: ByteArray) {
        this._handle = create(byteArray)
        this.size = byteArray.size
    }

    private constructor(uint8ArrayPtr: Long, size: Int) {
        this._handle = uint8ArrayPtr
        this.size = size
    }

    override fun toByteArray(): ByteArray {
        if (_handle == 0L) {
            throw USE_AFTER_FREE_EXCEPTION
        }
        return toByteArray(_handle, size)
    }

    override fun destroy() {
        if (_handle == 0L) {
            throw USE_AFTER_FREE_EXCEPTION
        }

        destroy(_handle)
        _handle = 0L
    }

    override fun dispose() {
        if (_handle == 0L) {
            throw USE_AFTER_FREE_EXCEPTION
        }
        _handle = 0L
    }

    private external fun create(byteArray: ByteArray): Long
    private external fun toByteArray(handle: Long, size: Int): ByteArray
    private external fun destroy(handle: Long)


}