package com.calmperson.api.gl.thread_safe_double_buffer

import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import kotlin.test.Test
import kotlin.test.assertEquals

class ThreadSafeDoubleBufferTest {

    private class ThreadSafeDoubleBufferImpl : ThreadSafeDoubleBuffer<List<String>, MutableList<String>>(
        front = mutableListOf(),
        back = mutableListOf()
    ) {
        override fun release() {

        }
    }

    private lateinit var doubleBuffer: ThreadSafeDoubleBuffer<List<String>, MutableList<String>>

    @Before
    fun setUp() {
        doubleBuffer = ThreadSafeDoubleBufferImpl()
    }

    @Test
    fun lockBackBuffer_locksSuccessfully() = runTest {
        val expectedFront = doubleBuffer.getFrontBuffer()
        val expectedBack = doubleBuffer.getBackBuffer()

        doubleBuffer.lockBackBuffer()
        doubleBuffer.swap()

        assertEquals(expectedFront, doubleBuffer.getFrontBuffer())
        assertEquals(expectedBack, doubleBuffer.getBackBuffer())
    }

    @Test
    fun unlockBackBuffer_lockUnlockSwap_swapsSuccessfully() = runTest {
        val expectedFront = doubleBuffer.getBackBuffer()
        val expectedBack = doubleBuffer.getFrontBuffer()

        doubleBuffer.lockBackBuffer()
        doubleBuffer.swap()
        doubleBuffer.unlockBackBuffer()
        doubleBuffer.swap()

        assertEquals(expectedFront, doubleBuffer.getFrontBuffer())
        assertEquals(expectedBack, doubleBuffer.getBackBuffer())
    }

    @Test
    fun swap_swapsSuccessfully() = runTest {
        val expectedFront = doubleBuffer.getBackBuffer()
        val expectedBack = doubleBuffer.getFrontBuffer()

        doubleBuffer.swap()

        assertEquals(expectedFront, doubleBuffer.getFrontBuffer())
        assertEquals(expectedBack, doubleBuffer.getBackBuffer())
    }

    @After
    fun tearDown() {

    }

}