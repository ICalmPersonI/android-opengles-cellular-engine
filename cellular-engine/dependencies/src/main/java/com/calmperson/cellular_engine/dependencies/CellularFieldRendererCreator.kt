package com.calmperson.cellular_engine.dependencies

import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.context.GlContextStatus
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.renderer.api.CellularFieldRenderer
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlinx.coroutines.flow.MutableSharedFlow

interface CellularFieldRendererCreator {
    fun create(
        onRenderGlContext: OnRenderGlContext,
        onRenderGlContextScope: OnRenderGlContextScope,
        deferredDeletionQueue: DeferredDeletionQueue,
        spatialGridManager: SpatialGridManager,
        spatialGridBoundsManager: SpatialGridBoundsManager,
        tileSize: TileSize,
        contextStatusSharedFlow: MutableSharedFlow<GlContextStatus>
    ): CellularFieldRenderer
}