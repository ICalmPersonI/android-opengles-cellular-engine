package com.calmperson.impl.gl.gl_object.context

import com.calmperson.api.gl.gl_object.context.GlContextFactory
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext

object GlContextFactoryImpl : GlContextFactory {

    override fun createOnRenderGlContext(): OnRenderGlContext {
        return OnRenderGlContextImpl()
    }

    override fun createOffRenderGlContext(): OffRenderGlContext {
        return OffRenderGlContextImpl()
    }

}