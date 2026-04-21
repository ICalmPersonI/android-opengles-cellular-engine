package com.calmperson.factory.api

import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.GlContextFactory
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessorFactory
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.renderer.api.CellularFieldRenderer
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileSize

/**
 * This factory is the sole and authoritative point for creating objects
 * within the `cellular-engine` module.
 * Instantiating classes or using implementation details directly,
 * instead of going through this factory, may lead to undefined or
 * unexpected behavior.
 */
interface CellularEngineFactory {

    val glContextFactory: GlContextFactory
    val glContextScopeFactory: GlContextScopeFactory
    val offRenderProcessorFactory: OffRenderProcessorFactory

    fun createOffRenderProcessor(offRenderGlContextScope: OffRenderGlContextScope): OffRenderProcessor
    fun createRenderer(
        onRenderGlContext: OnRenderGlContext,
        onRenderGlContextScope: OnRenderGlContextScope,
        spatialGridManager: SpatialGridManager,
        spatialGridBoundsManager: SpatialGridBoundsManager,
        tileSize: TileSize
    ): CellularFieldRenderer
    fun createSpatialGridManager(
        offRenderProcessor: OffRenderProcessor,
        offRenderGlContextScope: OffRenderGlContextScope,
    ): SpatialGridManager
    fun createSpatialGridBoundsManager(): SpatialGridBoundsManager
}