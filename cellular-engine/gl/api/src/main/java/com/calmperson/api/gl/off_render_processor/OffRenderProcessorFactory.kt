package com.calmperson.api.gl.off_render_processor

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory

interface OffRenderProcessorFactory {
    fun create(
        offRenderGlContextScope: OffRenderGlContextScope,
        glObjectFactory: GlObjectFactory
    ): OffRenderProcessor
}