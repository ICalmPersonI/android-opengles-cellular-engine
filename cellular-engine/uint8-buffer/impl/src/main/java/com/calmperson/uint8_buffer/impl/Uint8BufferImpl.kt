package com.calmperson.uint8_buffer.impl

import com.calmperson.uint8_buffer.api.Uint8Buffer

class Uint8BufferImpl : Uint8Buffer {

    companion object {
        init {
            System.loadLibrary("uint8-buffer")
        }
    }

    private var _handle: Long

    val size: Int

    constructor(byteArray: ByteArray) {
        this._handle = create(byteArray)
        this.size = byteArray.size
        assertCreation()
    }

    private constructor(uint8ArrayPtr: Long, size: Int) {
        this._handle = uint8ArrayPtr
        this.size = size
        assertCreation()
    }

    fun getHandle(): Long {
        assertUseAfterFree()
        return _handle
    }

    override fun toByteArray(): ByteArray {
        assertUseAfterFree()
        return toByteArray(_handle, size)
    }

    override fun destroy() {
        assertUseAfterFree()
        destroy(_handle)
        _handle = 0L
    }

    override fun dispose() {
         assertUseAfterFree()
        _handle = 0L
    }

    private fun assertUseAfterFree() {
        if (_handle == 0L) {
            throw  IllegalStateException("${this::class.simpleName} has been destroyed, disposed, or not initialized.")
        }
    }

    private fun assertCreation() {
        if (_handle == 0L) {
            throw IllegalStateException("${this::class.simpleName} creation failed.")
        }
    }

    private external fun create(byteArray: ByteArray): Long
    private external fun toByteArray(handle: Long, size: Int): ByteArray
    private external fun destroy(handle: Long)


}