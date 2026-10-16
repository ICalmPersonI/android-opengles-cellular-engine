package com.calmperson.cellular_engine.dependencies

import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.GlContextStatus
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.renderer.api.CellularFieldRenderer
import com.calmperson.spatial_grid.api.SpatialGridManager
import kotlinx.coroutines.flow.MutableSharedFlow

interface CellularFieldRendererCreator {
    fun create(
        onRenderGlContext: OnRenderGlContext,
        onRenderGlContextScope: OnRenderGlContextScope,
        spatialGridManager: SpatialGridManager,
        contextStatusSharedFlow: MutableSharedFlow<GlContextStatus>,
        tileSize: Int
    ): CellularFieldRenderer
}