package com.calmperson.uint8_buffer.api

/**
 * Wrapper for sharing a native pointer to a `uint8_t buffer`
 * (byte buffer allocated in native C/C++ code) between modules.
 */
interface Uint8Buffer {

    val size: Int

    /**
     * Returns a copy of the data as a ByteArray.
     */
    fun toByteArray(): ByteArray

    /**
     * Makes this Uint8Buffer inactive and frees the data pointer.
     * Use this only if Uint8Buffer owns the data.
     */
    fun destroy()

    /**
     * Makes this Uint8Buffer inactive without freeing the data pointer.
     * Use this if Uint8Buffer is not responsible for the data.
     * Primarily intended to prevent use-after-free errors.
     */
    fun dispose()
}