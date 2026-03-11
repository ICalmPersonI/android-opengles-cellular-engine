package com.calmperson.impl.gl.native_object

import com.calmperson.impl.gl.NativeObject
import org.junit.After
import org.junit.Before
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.fail

class NativeObjectTest {

    private class NativeObjectImpl : NativeObject() {
        fun assertUseAfterFreeImpl() { super.assertUseAfterFree() }
        fun assertTypeImpl(obj: Any) { super.assertType<NativeObjectImpl>(obj) }
        fun initializeImpl(handle: Long) { super.initialize(handle) }
        fun isInitializedImpl(): Boolean { return super.isInitialized() }
        fun onDestroyImpl() { onDestroy {  } }
    }

    private lateinit var nativeObject: NativeObjectImpl

    private fun checkThrowsIllegalState(code: () -> Unit) {
        try {
            code.invoke()
            fail("Expected IllegalStateException to be thrown")
        } catch (_: IllegalStateException) {}
    }


    @Before
    fun setUp() {
        nativeObject = NativeObjectImpl()
    }

    @Test
    fun assertUseAfterFree_ObjectIsNotInitialized_ThrowsException() = checkThrowsIllegalState {
        nativeObject.assertUseAfterFreeImpl()
    }

    @Test
    fun assertUseAfterFree_ObjectDestroyed_ThrowsException() = checkThrowsIllegalState {
        nativeObject.initializeImpl(1)
        nativeObject.onDestroyImpl()
        nativeObject.assertUseAfterFreeImpl()
    }

    @Test
    fun assertUseAfterFree_ObjectIsInitialized_DoesNotThrowException() {
        nativeObject.initializeImpl(1)
        nativeObject.assertUseAfterFreeImpl()
    }

    @Test
    fun assertType_SameType_DoesNotThrowException() {
        nativeObject.assertTypeImpl(NativeObjectImpl())
    }

    @Test
    fun assertType_DifferentType_ThrowsException() = checkThrowsIllegalState {
        val obj = String(byteArrayOf())
        nativeObject.assertTypeImpl(obj)
    }

    @Test
    fun initialize_ObjectIsNotInitialized_DoesNotThrowException() {
        nativeObject.initializeImpl(1)
    }

    @Test
    fun initialize_ObjectDestroyed_ThrowsException() = checkThrowsIllegalState {
        nativeObject.initializeImpl(1)
        nativeObject.onDestroyImpl()
        nativeObject.initializeImpl(2)
    }

    @Test
    fun initialize_ObjectIsInitialized_ThrowsException() = checkThrowsIllegalState {
        nativeObject.initializeImpl(1)
        nativeObject.initializeImpl(2)
    }

    @Test
    fun isInitialized_ObjectIsNotInitialized_ReturnsFalse() {
        assertFalse(nativeObject.isInitializedImpl())
    }

    @Test
    fun isInitialized_ObjectIsInitialized_ReturnsTrue() {
        nativeObject.initializeImpl(1)
        assertTrue(nativeObject.isInitializedImpl())
    }

    @Test
    fun isInitialized_ObjectDestroyed_ReturnsTrue() {
        nativeObject.initializeImpl(1)
        nativeObject.onDestroyImpl()
        assertTrue(nativeObject.isInitializedImpl())
    }

    @Test
    fun getHandle_ObjectIsNotInitialized_ThrowsException() = checkThrowsIllegalState {
        nativeObject.getHandle()
    }

    @Test
    fun getHandle_ObjectDestroyed_ThrowsException() = checkThrowsIllegalState {
        nativeObject.initializeImpl(1)
        nativeObject.onDestroyImpl()
        nativeObject.getHandle()
    }

    @Test
    fun getHandle_ObjectIsInitialized_DoesNotThrowException() {
        nativeObject.initializeImpl(1)
        nativeObject.getHandle()
    }

    @Test
    fun onDestroy_ObjectIsNotInitialized_DoesNotThrowException() {
        nativeObject.onDestroyImpl()
    }

    @Test
    fun onDestroy_ObjectIsInitialized_DoesNotThrowException() {
        nativeObject.initializeImpl(1)
        nativeObject.onDestroyImpl()
    }

    @Test
    fun onDestroy_ObjectDestroyed_ThrowsException() = checkThrowsIllegalState {
        nativeObject.initializeImpl(1)
        nativeObject.onDestroyImpl()
        nativeObject.onDestroyImpl()
    }

    @After
    fun tearDown() {

    }

}