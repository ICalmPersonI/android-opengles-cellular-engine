package com.calmperson.impl.gl

import com.calmperson.api.gl.NativeObject

internal abstract class NativeObjectImpl : NativeObject {

    protected var handle: Long = 0L

    protected fun assertUseAfterFree() {
        if (handle == 0L) {
            throw IllegalStateException("${this::class.simpleName} has been destroyed, disposed, or not initialized.")
        }
    }

    protected fun assertCreation() {
        if (handle == 0L) {
            throw IllegalStateException("${this::class.simpleName} creation failed.")
        }
    }

    protected inline fun <reified T> assertType(obj: Any) {
        if (obj !is T) {
            throw IllegalStateException("Type mismatch. Required internal type: ${T::class.simpleName}, actual: ${obj::class.qualifiedName}")
        }
    }

    internal fun getHandle(): Long {
        assertUseAfterFree()
        return handle
    }

}