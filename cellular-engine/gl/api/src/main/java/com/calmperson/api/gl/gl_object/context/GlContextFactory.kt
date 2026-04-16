package com.calmperson.api.gl.gl_object.context

interface GlContextFactory {
    fun createOnRenderGlContext(): OnRenderGlContext
    fun createOffRenderGlContext(): OffRenderGlContext
}