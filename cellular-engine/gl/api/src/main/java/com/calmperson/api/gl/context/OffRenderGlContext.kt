package com.calmperson.api.gl.context

import com.calmperson.api.gl.NativeObject


interface OffRenderGlContext : NativeObject {
    suspend fun initialize(onRenderGlContext: OnRenderGlContext)
    suspend fun makeContextCurrent()

}