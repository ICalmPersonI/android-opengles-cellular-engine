package com.calmperson.api.gl.off_render_processor

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope

interface OffRenderProcessorFactory {
    fun create(offRenderGlContextScope: OffRenderGlContextScope): OffRenderProcessor
}