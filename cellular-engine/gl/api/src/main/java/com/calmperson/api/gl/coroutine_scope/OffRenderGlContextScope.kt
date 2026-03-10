package com.calmperson.api.gl.coroutine_scope

import kotlinx.coroutines.CoroutineScope

interface OffRenderGlContextScope : CoroutineScope {
    fun release()
}