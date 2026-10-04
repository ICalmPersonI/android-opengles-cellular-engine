package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileArray

object SpatialGridManagerFactory {

    fun create(
        offRenderProcessor: OffRenderProcessor,
        glObjectFactory: GlObjectFactory,
        deferredDeletionQueue: DeferredDeletionQueue,
        spatialGridSize: TileArray
    ): SpatialGridManager {
        return SpatialGridManagerImpl(
            offRenderProcessor = offRenderProcessor,
            glObjectFactory = glObjectFactory,
            deferredDeletionQueue = deferredDeletionQueue,
            spatialGridSize = spatialGridSize
        )
    }

}