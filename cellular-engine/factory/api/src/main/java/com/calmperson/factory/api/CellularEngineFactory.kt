package com.calmperson.factory.api

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.render.api.RenderThread
import com.calmperson.spatial_grid.api.SpatialGridManager

interface CellularEngineFactory {

    fun createOnRenderGlContextScope(): OnRenderGlContextScope
    fun createOffRenderGlContextScope(): OffRenderGlContextScope

    fun createOnRenderGlContext(): OnRenderGlContext
    fun createOffRenderGlContext(): OffRenderGlContext

    fun createOffRenderProcessor(offRenderGlContextScope: OffRenderGlContextScope): OffRenderProcessor
    fun createRenderThread(
        onRenderGlContext: OnRenderGlContext,
        onRenderGlContextScope: OnRenderGlContextScope,
        spatialGridManager: SpatialGridManager,
        spatialGridBoundsManager: SpatialGridBoundsManager
    ): RenderThread
    fun createSpatialGridManager(offRenderProcessor: OffRenderProcessor): SpatialGridManager
    fun createSpatialGridBoundsManager(): SpatialGridBoundsManager
}