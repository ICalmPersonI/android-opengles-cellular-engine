package com.calmperson.impl.gl

import android.util.Log
import com.calmperson.api.gl.NativeObject

internal abstract class NativeObjectImpl : NativeObject {

    private var handle: Long? = null

    protected fun assertUseAfterFree() {
        if (handle == null) {
            throw IllegalStateException("${this::class.simpleName} has not been initialized.")
        }
        if (handle == 0L) {
            throw IllegalStateException("${this::class.simpleName} has been destroyed.")
        }
    }

    protected inline fun <reified T> assertType(obj: Any) {
        if (obj !is T) {
            throw IllegalStateException("Type mismatch. Required internal type: ${T::class.simpleName}, actual: ${obj::class.qualifiedName}")
        }
    }

    protected fun setHandle(handle: Long) {
        if (this.handle != null) {
            throw IllegalStateException("Attempted to set handle while ${this::class.simpleName} is deleted or active.")
        }
        if (handle == 0L) {
            throw IllegalStateException("${this::class.simpleName} creation failed.")
        }
        this.handle = handle
    }

    protected fun isInitialized(): Boolean {
        return handle != null
    }

    internal fun getHandle(): Long {
        assertUseAfterFree()
        return handle!!
    }

    protected fun onDestroy(destroy: (Long) -> Unit) {
        if (handle == null) {
            Log.i(this::class.simpleName, "Attempted to destroy while ${this::class.simpleName} is not initialized.")
        } else {
            assertUseAfterFree()
            destroy(handle!!)
            handle = 0L
        }
    }

}