package com.calmperson.impl.gl.gl_object.context

import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext

object GlContextFactory {

    fun createOnRenderGlContext(): OnRenderGlContext {
        return OnRenderGlContextImpl()
    }

    fun createOffRenderGlContext(): OffRenderGlContext {
        return OffRenderGlContextImpl()
    }

}