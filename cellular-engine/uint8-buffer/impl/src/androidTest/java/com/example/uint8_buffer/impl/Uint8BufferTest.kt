package com.example.uint8_buffer.impl

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.fail

@RunWith(AndroidJUnit4::class)
class Uint8BufferTest {

    private var uint8Buffer: Uint8Buffer? = null

    @Before
    fun setUp() {

    }

    @Test
    fun create_EmptyByteArray_Success() {
        val data = byteArrayOf()
        uint8Buffer = Uint8BufferImpl(data)
        assertNotNull(uint8Buffer)
        assertContentEquals(data, uint8Buffer!!.toByteArray())
    }

    @Test
    fun create_ByteArrayIsNotEmpty_Success() {
        val data = ByteArray(100) { i -> i.toByte()}
        uint8Buffer = Uint8BufferImpl(data)
        assertNotNull(uint8Buffer)
        assertContentEquals(data, uint8Buffer!!.toByteArray())
    }

    @Test
    fun toByteArray_Success() {
        val data = ByteArray(100) { i -> i.toByte()}
        uint8Buffer = Uint8BufferImpl(data)
        assertNotNull(uint8Buffer)
        assertContentEquals(data, uint8Buffer!!.toByteArray())
    }

    @Test
    fun toByteArray_AfterDestroy_ThrowsException() {
        val data = ByteArray(100) { i -> i.toByte()}
        uint8Buffer = Uint8BufferImpl(data)
        assertNotNull(uint8Buffer)
        uint8Buffer!!.destroy()
        try {
            uint8Buffer!!.toByteArray()
            fail("Destroyed uint8buffer should throw exception.")
        } catch (e: IllegalStateException) {
            assertEquals("Uint8Buffer has been destroyed, disposed, or not initialized.", e.message)
        }
    }

    @Test
    fun toByteArray_AfterDispose_ThrowsException() {
        val data = ByteArray(5) { i -> i.toByte()}
        uint8Buffer = Uint8BufferImpl(data)
        assertNotNull(uint8Buffer)
        uint8Buffer!!.dispose()
        try {
            uint8Buffer!!.toByteArray()
            fail("Disposed uint8buffer should throw exception.")
        } catch (e: IllegalStateException) {
            assertEquals("Uint8Buffer has been destroyed, disposed, or not initialized.", e.message)
        }
    }

    @Test
    fun destroy_Success_DoesNotCrash() {
        uint8Buffer = Uint8BufferImpl(byteArrayOf())
        assertNotNull(uint8Buffer)
        uint8Buffer!!.destroy()
    }

    @Test
    fun destroy_AfterDestroy_ThrowsException() {
        uint8Buffer = Uint8BufferImpl(byteArrayOf())
        assertNotNull(uint8Buffer)
        uint8Buffer!!.destroy()
        try {
            uint8Buffer!!.destroy()
            fail("Destroyed uint8buffer should throw exception.")
        } catch (e: IllegalStateException) {
            assertEquals("Uint8Buffer has been destroyed, disposed, or not initialized.", e.message)
        }
    }

    @Test
    fun destroy_AfterDispose_ThrowsException() {
        uint8Buffer = Uint8BufferImpl(byteArrayOf())
        assertNotNull(uint8Buffer)
        uint8Buffer!!.dispose()
        try {
            uint8Buffer!!.destroy()
            fail("Disposed uint8buffer should throw exception.")
        } catch (e: IllegalStateException) {
            assertEquals("Uint8Buffer has been destroyed, disposed, or not initialized.", e.message)
        }
    }

    @Test
    fun dispose_Success_DoesNotCrash() {
        uint8Buffer = Uint8BufferImpl(byteArrayOf())
        assertNotNull(uint8Buffer)
        uint8Buffer!!.dispose()
    }

    @Test
    fun dispose_AfterDestroy_ThrowsException() {
        uint8Buffer = Uint8BufferImpl(byteArrayOf())
        assertNotNull(uint8Buffer)
        uint8Buffer!!.destroy()
        try {
            uint8Buffer!!.dispose()
            fail("Destroyed uint8buffer should throw exception.")
        } catch (e: IllegalStateException) {
            assertEquals("Uint8Buffer has been destroyed, disposed, or not initialized.", e.message)
        }
    }

    @Test
    fun dispose_AfterDispose_ThrowsException() {
        uint8Buffer = Uint8BufferImpl(byteArrayOf())
        assertNotNull(uint8Buffer)
        uint8Buffer!!.dispose()
        try {
            uint8Buffer!!.dispose()
            fail("Disposed uint8buffer should throw exception.")
        } catch (e: IllegalStateException) {
            assertEquals("Uint8Buffer has been destroyed, disposed, or not initialized.", e.message)
        }
    }

    @After
    fun cleanUp() {
        try {
            uint8Buffer?.destroy()
        } catch (_: IllegalStateException) { }
    }

}