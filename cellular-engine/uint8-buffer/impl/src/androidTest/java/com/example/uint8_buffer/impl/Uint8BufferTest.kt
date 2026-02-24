package com.example.uint8_buffer.impl

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.calmperson.uint8_buffer.api.Uint8Buffer
import com.calmperson.uint8_buffer.impl.Uint8BufferImpl
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertNotNull

@RunWith(AndroidJUnit4::class)
class Uint8BufferTest {

    private var uint8Buffer: Uint8Buffer? = null

    @Before
    fun setUp() {

    }

    @Test
    fun create_ByteArrayIsEmpty_Success() {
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
    fun toByteArray_AfterDestroy_ReturnsEmptyArray() {
        val data = ByteArray(100) { i -> i.toByte()}
        uint8Buffer = Uint8BufferImpl(data)
        assertNotNull(uint8Buffer)
        uint8Buffer!!.destroy()
        assertContentEquals(byteArrayOf(), uint8Buffer!!.toByteArray())
    }

    @Test
    fun toByteArray_AfterDispose_ReturnsEmptyArray() {
        val data = ByteArray(5) { i -> i.toByte()}
        uint8Buffer = Uint8BufferImpl(data)
        assertNotNull(uint8Buffer)
        uint8Buffer!!.dispose()
        assertContentEquals(byteArrayOf(), uint8Buffer!!.toByteArray())
    }

    @Test
    fun destroy_Success_DoesNotCrash() {
        uint8Buffer = Uint8BufferImpl(byteArrayOf())
        assertNotNull(uint8Buffer)
        uint8Buffer!!.destroy()
    }

    @Test
    fun destroy_AfterDestroy_DoesNotCrash() {
        uint8Buffer = Uint8BufferImpl(byteArrayOf())
        assertNotNull(uint8Buffer)
        uint8Buffer!!.destroy()
        uint8Buffer!!.destroy()
    }

    @After
    fun cleanUp() {
        uint8Buffer?.destroy()
    }
}