package com.calmperson.uint8_buffer.impl

import com.calmperson.uint8_buffer.api.Uint8Buffer

class Uint8BufferImpl : Uint8Buffer {

    companion object {
        init {
            System.loadLibrary("uint8-buffer")
        }
    }

    private var handle: Long

    override val size: Int

    constructor(byteArray: ByteArray) {
        this.handle = create(byteArray)
        this.size = byteArray.size
        assertCreation()
    }

    private constructor(uint8ArrayPtr: Long, size: Int) {
        this.handle = uint8ArrayPtr
        this.size = size
        assertCreation()
    }

    fun getHandle(): Long {
        assertUseAfterFree()
        return handle
    }

    override fun toByteArray(): ByteArray {
        assertUseAfterFree()
        return toByteArray(handle, size)
    }

    override fun destroy() {
        assertUseAfterFree()
        destroy(handle)
        handle = 0L
    }

    override fun dispose() {
         assertUseAfterFree()
        handle = 0L
    }

    private fun assertUseAfterFree() {
        if (handle == 0L) {
            throw  IllegalStateException("${this::class.simpleName} has been destroyed or disposed.")
        }
    }

    private fun assertCreation() {
        if (handle == 0L) {
            throw IllegalStateException("${this::class.simpleName} creation failed.")
        }
    }

    private external fun create(byteArray: ByteArray): Long
    private external fun toByteArray(handle: Long, size: Int): ByteArray
    private external fun destroy(handle: Long)

}