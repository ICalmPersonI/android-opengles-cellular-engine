package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.impl.repository.SpatialGridInstanceLocalRepository

object SpatialGridManagerFactory {

    fun create(
        offRenderProcessor: OffRenderProcessor,
        glObjectAllocator: GlObjectAllocator,
        fileReader: FileReader,
        fileWriter: FileWriter
    ): SpatialGridManager {
        return SpatialGridManagerImpl(
            offRenderProcessor = offRenderProcessor,
            glObjectAllocator = glObjectAllocator,
            repository = SpatialGridInstanceLocalRepository(
                version = 1,
                offRenderProcessor = offRenderProcessor,
                glObjectAllocator = glObjectAllocator,
                fileReader = fileReader,
                fileWriter = fileWriter
            )
        )
    }

}