package com.calmperson.api.gl.coroutine_scope

interface GlContextScopeFactory {
    fun createOnRenderGlContextScope(): OnRenderGlContextScope
    fun createOffRenderGlContextScope(): OffRenderGlContextScope
}