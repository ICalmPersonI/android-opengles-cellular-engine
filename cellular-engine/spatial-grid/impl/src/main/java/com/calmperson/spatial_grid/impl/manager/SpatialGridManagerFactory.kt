package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.impl.repository.SpatialGridInstanceLocalRepository

object SpatialGridManagerFactory {

    fun create(
        offRenderProcessor: OffRenderProcessor,
        offRenderGlContextScope: OffRenderGlContextScope,
        glObjectFactory: GlObjectFactory,
        fileReader: FileReader,
        fileWriter: FileWriter
    ): SpatialGridManager {
        return SpatialGridManagerImpl(
            offRenderProcessor = offRenderProcessor,
            offRenderGlContextScope = offRenderGlContextScope,
            glObjectFactory = glObjectFactory,
            repository = SpatialGridInstanceLocalRepository(
                version = 1,
                offRenderProcessor = offRenderProcessor,
                glObjectFactory = glObjectFactory,
                fileReader = fileReader,
                fileWriter = fileWriter
            )
        )
    }

}