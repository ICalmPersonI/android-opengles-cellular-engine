package com.calmperson.cellular_engine.dependencies

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.spatial_grid.api.SpatialGridManager

interface SpatialGridManagerCreator {
    fun create(
        offRenderProcessor: OffRenderProcessor,
        offRenderGlContextScope: OffRenderGlContextScope,
    ): SpatialGridManager
}