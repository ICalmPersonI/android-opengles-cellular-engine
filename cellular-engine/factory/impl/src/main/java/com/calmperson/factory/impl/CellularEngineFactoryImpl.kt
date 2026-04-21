package com.calmperson.factory.impl

import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.GlContextFactory
import com.calmperson.factory.api.CellularEngineFactory
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.api.gl.off_render_processor.OffRenderProcessorFactory
import com.calmperson.impl.gl.gl_object.factory.GlObjectFactoryImpl
import com.calmperson.impl.gl.camera.OrthographicCameraFactory
import com.calmperson.impl.gl.coroutine_score.GlContextScopeFactoryImpl
import com.calmperson.impl.gl.gl_object.context.GlContextFactoryImpl
import com.calmperson.impl.gl.off_render_processor.OffRenderProcessorFactoryImpl
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.layout.dynamic_tree.impl.DynamicTreeFactory
import com.calmperson.layout.dynamic_tree.impl.PlacementResolverImpl
import com.calmperson.layout.impl.SpatialGridBoundsManagerFactory
import com.calmperson.local_storage.impl.FileReaderImpl
import com.calmperson.local_storage.impl.FileWriterImpl
import com.calmperson.renderer.CellularFieldRendererFactory
import com.calmperson.renderer.api.CellularFieldRenderer
import com.calmperson.render.native_ops.impl.TextBuilderImpl
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.spatial_grid.impl.manager.SpatialGridManagerFactory

object CellularEngineFactoryImpl : CellularEngineFactory {

    override val glContextFactory: GlContextFactory = GlContextFactoryImpl
    override val glContextScopeFactory: GlContextScopeFactory = GlContextScopeFactoryImpl
    override val offRenderProcessorFactory: OffRenderProcessorFactory = OffRenderProcessorFactoryImpl

    override fun createOffRenderProcessor(
        offRenderGlContextScope: OffRenderGlContextScope
    ): OffRenderProcessor {
        return OffRenderProcessorFactoryImpl.create(
            offRenderGlContextScope = offRenderGlContextScope
        )
    }

    override fun createRenderer(
        onRenderGlContext: OnRenderGlContext,
        onRenderGlContextScope: OnRenderGlContextScope,
        spatialGridManager: SpatialGridManager,
        spatialGridBoundsManager: SpatialGridBoundsManager,
        tileSize: TileSize
    ): CellularFieldRenderer {
        return CellularFieldRendererFactory.create(
            onRenderGlContext = onRenderGlContext,
            onRenderGlContextScope = onRenderGlContextScope,
            glObjectFactory = GlObjectFactoryImpl,
            worldCamera = OrthographicCameraFactory.create(),
            debugCamera = OrthographicCameraFactory.create(),
            textBuilder = TextBuilderImpl,
            spatialGridInstanceProvider = spatialGridManager,
            spatialGridBoundsProvider = spatialGridBoundsManager,
            tileSize = tileSize
        )
    }

    override fun createSpatialGridManager(
        offRenderProcessor: OffRenderProcessor,
        offRenderGlContextScope: OffRenderGlContextScope,
    ): SpatialGridManager {
        return SpatialGridManagerFactory.create(
            offRenderProcessor = offRenderProcessor,
            offRenderGlContextScope = offRenderGlContextScope,
            glObjectFactory = GlObjectFactoryImpl,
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