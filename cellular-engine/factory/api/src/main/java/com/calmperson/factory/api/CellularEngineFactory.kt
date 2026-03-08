package com.calmperson.factory.api

import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.render.api.RenderThread
import com.calmperson.spatial_grid.api.SpatialGridManager

interface CellularEngineFactory {
    fun createOnRenderContextExecutor(): OnRenderGlContextExecutor
    fun createOffRenderContextExecutor(): OffRenderGlContextExecutor
    fun createOffRenderProcessor(offRenderGlContextExecutor: OffRenderGlContextExecutor): OffRenderProcessor
    fun createRenderThread(
        onRenderGlContextExecutor: OnRenderGlContextExecutor,
        spatialGridManager: SpatialGridManager,
        spatialGridBoundsManager: SpatialGridBoundsManager
    ): RenderThread
    fun createSpatialGridManager(offRenderProcessor: OffRenderProcessor): SpatialGridManager
    fun createSpatialGridBoundsManager(): SpatialGridBoundsManager
}