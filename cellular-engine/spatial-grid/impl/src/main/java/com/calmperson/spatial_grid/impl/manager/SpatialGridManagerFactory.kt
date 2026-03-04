package com.calmperson.spatial_grid.impl.manager

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.impl.processor.SpatialGridProcessorImpl
import com.calmperson.spatial_grid.impl.processor.metric.SpatialGridProcessorMetricBroadcast
import com.calmperson.spatial_grid.impl.repository.SpatialGridInstanceLocalRepository

object SpatialGridManagerFactory {

    fun create(
        offRenderGlContextExecutor: OffRenderGlContextExecutor,
        glObjectAllocator: GlObjectAllocator,
        fileReader: FileReader,
        fileWriter: FileWriter
    ): SpatialGridManager {
        val processorMetricBroadcast = SpatialGridProcessorMetricBroadcast()
        val processor = SpatialGridProcessorImpl(
            offRenderGlContextExecutor = offRenderGlContextExecutor,
            glObjectAllocator = glObjectAllocator,
            metricBroadcast = processorMetricBroadcast
        )
        return SpatialGridManagerImpl(
            processorMetricBroadcast = processorMetricBroadcast,
            spatialGridProcessor = processor,
            glObjectAllocator = glObjectAllocator,
            repository = SpatialGridInstanceLocalRepository(
                version = 1,
                spatialGridProcessor = processor,
                glObjectAllocator = glObjectAllocator,
                fileReader = fileReader,
                fileWriter = fileWriter
            )
        )
    }

}