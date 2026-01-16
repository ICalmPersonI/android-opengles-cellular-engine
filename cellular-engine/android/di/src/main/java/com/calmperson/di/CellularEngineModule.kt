package com.calmperson.di


import com.calmperson.api.core.scene.SimulationBoundsManager
import com.calmperson.api.core.simulation.SimulationManager
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.impl.core.scene.aabbtree.AABBTreeTripleBuffer
import com.calmperson.impl.core.scene.simulation.bounds.SimulationBoundsManagerImpl
import com.calmperson.impl.core.simulation.SimulationManagerImpl
import com.calmperson.impl.gl.camera.OrthographicCameraImpl
import com.calmperson.impl.gl.executor.OffRenderGlContextExecutorImpl
import com.calmperson.impl.gl.executor.OnRenderGlContextExecutorImpl
import com.calmperson.impl.gl.fence.FenceImpl
import com.calmperson.impl.gl.frame_buffer_object.FrameBufferObjectImpl
import com.calmperson.impl.gl.geometry.FullscreenQuadImpl
import com.calmperson.impl.gl.geometry.RectFrameImpl
import com.calmperson.impl.gl.geometry.UnitQuadImpl
import com.calmperson.impl.gl.render_entry_point.ProceduralGridRendererImpl
import com.calmperson.impl.gl.render_entry_point.SimulationFrameRendererImpl
import com.calmperson.impl.gl.render_entry_point.SimulationRendererImpl
import com.calmperson.impl.gl.shader_program.ShaderProgramImpl
import com.calmperson.impl.gl.texture.TextureImpl
import com.calmperson.impl.serializer.SimulationBoundsDeserializer
import com.calmperson.impl.serializer.SimulationBoundsSerializer
import com.calmperson.impl.serializer.SimulationDeserializer
import com.calmperson.impl.serializer.SimulationSerializer
import com.calmperson.impl.local_storage.repository.SimulationBoundsRepositoryImpl
import com.calmperson.impl.local_storage.repository.SimulationRepositoryImpl
import com.calmperson.render.RenderThreadImpl
import com.calmperson.render.api.RenderThread
import com.calmperson.spatial_grid.impl.grid.SpatialGridTripleBufferFactoryImpl
import com.calmperson.spatial_grid.impl.processor.SimulationProcessorImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
public class CellularEngineModule {

    @Singleton
    @Provides
    public fun provideSimulationManager(
        offRenderGlContextExecutor: OffRenderGlContextExecutor
    ): SimulationManager {
        return SimulationManagerImpl(
            repository = SimulationRepositoryImpl(
                serializer = SimulationSerializer(),
                deserializer = SimulationDeserializer(),
            ),
            simulationProcessor = SimulationProcessorImpl(
                offRenderGlContextExecutor = offRenderGlContextExecutor,
                fullscreenQuad = lazy { FullscreenQuadImpl() },
                fbo = lazy { FrameBufferObjectImpl() },
                fenceFactory = { FenceImpl() },
                shaderCompiler = { vertex, fragment -> ShaderProgramImpl(vertex, fragment) }
            ),
            spatialGridTripleBufferFactory = SpatialGridTripleBufferFactoryImpl(
                glContextExecutor = offRenderGlContextExecutor,
                textureFactory = { width, height -> TextureImpl(width, height) }
            ),
        )
    }

    @Singleton
    @Provides
    public fun provideSimulationBoundsManager(): SimulationBoundsManager {
        return SimulationBoundsManagerImpl(
            repository = SimulationBoundsRepositoryImpl(
                serializer = SimulationBoundsSerializer(),
                deserializer = SimulationBoundsDeserializer(),
            ),
            aabbTreeTripleBuffer = AABBTreeTripleBuffer()
        )
    }

    @Singleton
    @Provides
    public fun provideOffrenderGlContextExecutor(): OffRenderGlContextExecutor {
        return OffRenderGlContextExecutorImpl("OffRenderThread")
    }

    @Singleton
    @Provides
    public fun provideOnrenderGlContextExecutor(): OnRenderGlContextExecutor {
        return OnRenderGlContextExecutorImpl("OnRenderThread")
    }

    @Singleton
    @Provides
    public fun provideRenderThread(
        glContextExecutor: OnRenderGlContextExecutor,
        simulationProvider: SimulationManager,
        simulationBoundsProvider: SimulationBoundsManager
    ): RenderThread {
        return RenderThreadImpl(
            openGlContextExecutor = glContextExecutor,
            orthographicCamera = OrthographicCameraImpl(),
            simulationRenderer = SimulationRendererImpl(),
            simulationFrameRenderer = SimulationFrameRendererImpl(),
            proceduralGridRenderer = ProceduralGridRendererImpl(),
            fullscreenQuad = lazy { FullscreenQuadImpl() },
            unitQuad = lazy { UnitQuadImpl() },
            rectFrame = lazy { RectFrameImpl() },
            shaderCompiler = { vertex, fragment -> ShaderProgramImpl(vertex, fragment) },
            simulationProvider = simulationProvider,
            simulationBoundsProvider = simulationBoundsProvider,
        )
    }

}