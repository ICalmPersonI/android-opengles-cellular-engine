package com.calmperson.api.gl.coroutine_scope

import kotlinx.coroutines.CoroutineScope

interface OnRenderGlContextScope : CoroutineScope {
    fun release()
}