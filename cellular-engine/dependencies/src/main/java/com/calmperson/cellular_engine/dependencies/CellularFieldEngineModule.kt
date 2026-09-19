package com.calmperson.cellular_engine.dependencies


import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.context.GlContextStatus
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.cellular_engine.rule.api.RuleFactory
import com.calmperson.gl.session.api.GlSession
import com.calmperson.gl.session.api.GlSessionModule
import com.calmperson.gl.session.impl.GlSessionImpl
import com.calmperson.impl.gl.camera.OrthographicCameraFactory
import com.calmperson.impl.gl.coroutine_scope.GlContextScopeFactoryImpl
import com.calmperson.impl.gl.gl_object.context.GlContextFactoryImpl
import com.calmperson.impl.gl.gl_object.factory.GlObjectFactoryImpl
import com.calmperson.impl.gl.off_render_processor.OffRenderProcessorFactoryImpl
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.layout.dynamic_tree.impl.DynamicTreeFactory
import com.calmperson.layout.dynamic_tree.impl.PlacementResolverImpl
import com.calmperson.layout.impl.SpatialGridBoundsManagerFactory
import com.calmperson.renderer.CellularFieldRendererFactory
import com.calmperson.renderer.api.CellularFieldRenderer
import com.calmperson.renderer.native_ops.impl.TextBuilderImpl
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.cellular_engine.rule.api.color_scheme.ColorSchemeFactory
import com.calmperson.spatial_grid.api.tile.TileSize
import com.calmperson.cellular_engine.rule.api.serializer.RuleSerializer
import com.calmperson.cellular_engine.rule.compiler.api.RuleCompiler
import com.calmperson.cellular_engine.rule.compiler.impl.RuleCompilerImpl
import com.calmperson.cellular_engine.rule.impl.RuleFactoryImpl
import com.calmperson.cellular_engine.rule.impl.color_scheme.ColorSchemeFactoryImpl
import com.calmperson.cellular_engine.rule.impl.serializer.RuleSerializerFactory
import com.calmperson.cellular_engine.rule.impl.shader.RuleShaderGeneratorImpl
import com.calmperson.spatial_grid.impl.manager.SpatialGridManagerFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.MutableSharedFlow
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class CellularFieldEngineModule {

    @Provides
    @Singleton
    fun provideRuleCompiler(): RuleCompiler = RuleCompilerImpl()

    @Provides
    @Singleton
    fun provideRuleSerializer(
        ruleFactory: RuleFactory,
        ruleCompiler: RuleCompiler
    ): RuleSerializer = RuleSerializerFactory.create(ruleFactory, ruleCompiler)

    @Provides
    @Singleton
    fun provideColorSchemeFactory(): ColorSchemeFactory = ColorSchemeFactoryImpl

    @Provides
    @Singleton
    fun provideRuleFactory(): RuleFactory = RuleFactoryImpl(
        shaderGenerator = RuleShaderGeneratorImpl(),
        colorSchemeFactory = ColorSchemeFactoryImpl
    )

    @Provides
    @Singleton
    fun provideGlSessionCreator(): GlSessionCreator = object : GlSessionCreator {
        override fun create(
            modules: List<GlSessionModule>
        ): GlSession = GlSessionImpl(
            glContextFactory = GlContextFactoryImpl,
            glContextScopeFactory = GlContextScopeFactoryImpl,
            offRenderProcessorFactory = OffRenderProcessorFactoryImpl,
            glObjectFactory = GlObjectFactoryImpl,
            modules = modules
        )
    }

    @Provides
    @Singleton
    fun provideCellularFieldRendererCreator(
    ): CellularFieldRendererCreator = object : CellularFieldRendererCreator {
        override fun create(
            onRenderGlContext: OnRenderGlContext,
            onRenderGlContextScope: OnRenderGlContextScope,
            spatialGridManager: SpatialGridManager,
            spatialGridBoundsManager: SpatialGridBoundsManager,
            tileSize: TileSize,
            contextStatusSharedFlow: MutableSharedFlow<GlContextStatus>
        ): CellularFieldRenderer = CellularFieldRendererFactory.create(
            onRenderGlContext = onRenderGlContext,
            onRenderGlContextScope = onRenderGlContextScope,
            glObjectFactory = GlObjectFactoryImpl,
            worldCamera = OrthographicCameraFactory.create(),
            debugCamera = OrthographicCameraFactory.create(),
            textBuilder = TextBuilderImpl,
            spatialGridInstanceProvider = spatialGridManager,
            spatialGridBoundsProvider = spatialGridBoundsManager,
            tileSize = tileSize,
            contextStatusSharedFlow = contextStatusSharedFlow
        )

    }

    @Provides
    @Singleton
    fun provideSpatialGridManagerCreator(
    ): SpatialGridManagerCreator = object : SpatialGridManagerCreator {
        override fun create(
            offRenderProcessor: OffRenderProcessor,
            deferredDeletionQueue: DeferredDeletionQueue
        ): SpatialGridManager = SpatialGridManagerFactory.create(
            offRenderProcessor = offRenderProcessor,
            glObjectFactory = GlObjectFactoryImpl,
            deferredDeletionQueue = deferredDeletionQueue
        )
    }

    @Provides
    @Singleton
    fun provideSpatialGridBoundsManagerCreator(
    ): SpatialGridBoundsManagerCreator = object : SpatialGridBoundsManagerCreator {
        override fun create(): SpatialGridBoundsManager = SpatialGridBoundsManagerFactory.create(
            dynamicTree = DynamicTreeFactory.create(),
            placementResolver = PlacementResolverImpl
        )
    }

}
