package com.calmperson.factory.impl

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.factory.api.CellularEngineFactory
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.impl.gl.allocator.GlObjectAllocatorImpl
import com.calmperson.impl.gl.camera.OrthographicCameraFactory
import com.calmperson.impl.gl.coroutine_score.GlContextScopeFactory
import com.calmperson.impl.gl.gl_object.context.GlContextFactory
import com.calmperson.impl.gl.off_render_processor.OffRenderProcessorFactory
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.layout.dynamic_tree.impl.DynamicTreeFactory
import com.calmperson.layout.dynamic_tree.impl.PlacementResolverImpl
import com.calmperson.layout.impl.SpatialGridBoundsManagerFactory
import com.calmperson.local_storage.impl.FileReaderImpl
import com.calmperson.local_storage.impl.FileWriterImpl
import com.calmperson.render.RenderThreadFactory
import com.calmperson.render.api.RenderThread
import com.calmperson.render.native_ops.impl.TextBuilderImpl
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.impl.manager.SpatialGridManagerFactory

object CellularEngineFactoryImpl : CellularEngineFactory {

    override fun createOnRenderGlContextScope(): OnRenderGlContextScope {
        return GlContextScopeFactory.createOnRenderGlContextScope()
    }

    override fun createOffRenderGlContextScope(): OffRenderGlContextScope {
        return GlContextScopeFactory.createOffRenderGlContextScope()
    }

    override fun createOnRenderGlContext(): OnRenderGlContext {
        return GlContextFactory.createOnRenderGlContext()
    }

    override fun createOffRenderGlContext(): OffRenderGlContext {
        return GlContextFactory.createOffRenderGlContext()
    }

    override fun createOffRenderProcessor(
        offRenderGlContextScope: OffRenderGlContextScope
    ): OffRenderProcessor {
        return OffRenderProcessorFactory.create(
            offRenderGlContextScope = offRenderGlContextScope
        )
    }

    override fun createRenderThread(
        onRenderGlContext: OnRenderGlContext,
        onRenderGlContextScope: OnRenderGlContextScope,
        spatialGridManager: SpatialGridManager,
        spatialGridBoundsManager: SpatialGridBoundsManager
    ): RenderThread {
        return RenderThreadFactory.create(
            onRenderGlContext = onRenderGlContext,
            onRenderGlContextScope = onRenderGlContextScope,
            glObjectAllocator = GlObjectAllocatorImpl,
            worldCamera = OrthographicCameraFactory.create(),
            debugCamera = OrthographicCameraFactory.create(),
            textBuilder = TextBuilderImpl,
            spatialGridInstanceProvider = spatialGridManager,
            spatialGridBoundsProvider = spatialGridBoundsManager
        )
    }

    override fun createSpatialGridManager(
        offRenderProcessor: OffRenderProcessor,
    ): SpatialGridManager {
        return SpatialGridManagerFactory.create(
            offRenderProcessor = offRenderProcessor,
            glObjectAllocator = GlObjectAllocatorImpl,
            fileReader = FileReaderImpl,
            fileWriter = FileWriterImpl
        )
    }

    override fun createSpatialGridBoundsManager(): SpatialGridBoundsManager {
        return SpatialGridBoundsManagerFactory.create(
            dynamicTree = DynamicTreeFactory.create(),
            placementResolver = PlacementResolverImpl,
            fileReader = FileReaderImpl,
            fileWriter = FileWriterImpl
        )
    }
}