package com.calmperson.factory

import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.impl.gl.allocator.GlObjectAllocatorImpl
import com.calmperson.impl.gl.camera.OrthographicCameraFactory
import com.calmperson.impl.gl.executor.OffRenderGlContextExecutorImpl
import com.calmperson.impl.gl.executor.OnRenderGlContextExecutorImpl
import com.calmperson.impl.gl.off_render_processor.OffRenderProcessorImpl
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.layout.dynamic_tree.impl.DynamicTreeImpl
import com.calmperson.layout.dynamic_tree.impl.PlacementResolverImpl
import com.calmperson.layout.impl.SpatialGridBoundsManagerFactory
import com.calmperson.local_storage.impl.FileReaderImpl
import com.calmperson.local_storage.impl.FileWriterImpl
import com.calmperson.render.RenderThreadFactory
import com.calmperson.render.api.RenderThread
import com.calmperson.render.native_ops.impl.TextBuilderImpl
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.impl.manager.SpatialGridManagerFactory

object CellularEngineFactory {

    fun createOnRenderContextExecutor(): OnRenderGlContextExecutor {
        return OnRenderGlContextExecutorImpl("OnRenderThread")
    }

    fun createOffRenderContextExecutor(): OffRenderGlContextExecutor {
        return OffRenderGlContextExecutorImpl("OffRenderThread")
    }

    fun createOffRenderProcessor(
        offRenderGlContextExecutor: OffRenderGlContextExecutor
    ): OffRenderProcessor {
        return OffRenderProcessorImpl(
            offRenderGlContextExecutor = offRenderGlContextExecutor,
            glObjectAllocator = GlObjectAllocatorImpl
        )
    }

    fun createRenderThread(
        onRenderGlContextExecutor: OnRenderGlContextExecutor,
        spatialGridManager: SpatialGridManager,
        spatialGridBoundsManager: SpatialGridBoundsManager
    ): RenderThread {
        return RenderThreadFactory.create(
            onRenderGlContextExecutor = onRenderGlContextExecutor,
            glObjectAllocator = GlObjectAllocatorImpl,
            worldCamera = OrthographicCameraFactory.create(),
            debugCamera = OrthographicCameraFactory.create(),
            textBuilder = TextBuilderImpl,
            spatialGridInstanceProvider = spatialGridManager,
            spatialGridBoundsProvider = spatialGridBoundsManager
        )
    }

    fun createSpatialGridManager(
        offRenderProcessor: OffRenderProcessor,
    ): SpatialGridManager {
        return SpatialGridManagerFactory.create(
            offRenderProcessor = offRenderProcessor,
            glObjectAllocator = GlObjectAllocatorImpl,
            fileReader = FileReaderImpl,
            fileWriter = FileWriterImpl
        )
    }

    fun createSpatialGridBoundsManager(): SpatialGridBoundsManager {
        return SpatialGridBoundsManagerFactory.create(
            dynamicTree = DynamicTreeImpl(),
            placementResolver = PlacementResolverImpl,
            fileReader = FileReaderImpl,
            fileWriter = FileWriterImpl
        )
    }
}