package com.calmperson.cellular_engine.dependencies

import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileArray

interface SpatialGridManagerCreator {
    fun create(
        offRenderProcessor: OffRenderProcessor,
        deferredDeletionQueue: DeferredDeletionQueue,
        spatialGridSize: TileArray
    ): SpatialGridManager
}