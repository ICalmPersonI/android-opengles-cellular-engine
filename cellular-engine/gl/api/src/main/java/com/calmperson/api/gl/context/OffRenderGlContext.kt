package com.calmperson.api.gl.context

import com.calmperson.api.gl.NativeObject


interface OffRenderGlContext : NativeObject {
    fun initialize(onRenderGlContext: OnRenderGlContext)
    fun makeContextCurrent()

}