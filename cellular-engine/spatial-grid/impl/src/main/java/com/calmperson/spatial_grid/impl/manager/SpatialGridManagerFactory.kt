package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.spatial_grid.api.SpatialGridManager

object SpatialGridManagerFactory {

    fun create(
        offRenderProcessor: OffRenderProcessor,
        offRenderGlContextScope: OffRenderGlContextScope,
        glObjectFactory: GlObjectFactory
    ): SpatialGridManager {
        return SpatialGridManagerImpl(
            offRenderProcessor = offRenderProcessor,
            offRenderGlContextScope = offRenderGlContextScope,
            glObjectFactory = glObjectFactory
        )
    }

}