package com.calmperson.di


import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.impl.gl.allocator.GlObjectAllocatorImpl
import com.calmperson.impl.gl.camera.OrthographicCameraImpl
import com.calmperson.impl.gl.executor.OffRenderGlContextExecutorImpl
import com.calmperson.impl.gl.executor.OnRenderGlContextExecutorImpl
import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.layout.impl.aabbtree.AABBTreeTripleBuffer
import com.calmperson.layout.impl.simulation_bounds.SimulationBoundsManagerImpl
import com.calmperson.layout.impl.simulation_bounds.SimulationBoundsRepository
import com.calmperson.render.RenderThreadImpl
import com.calmperson.render.api.RenderThread
import com.calmperson.render.native_ops.impl.TextBuilderImpl
import com.calmperson.simulation.api.rule.RuleBuilder
import com.calmperson.simulation.api.simulation.SimulationManager
import com.calmperson.simulation.impl.SimulationManagerImpl
import com.calmperson.simulation.impl.SimulationRepository
import com.calmperson.simulation.impl.spatial_grid.SpatialGridTripleBufferFactoryImpl
import com.calmperson.simulation.impl.spatial_grid.input_buffer.SpatialGridInputBufferTripleBufferFactoryImpl
import com.calmperson.simulation.impl.rule.RuleBuilderImpl
import com.calmperson.simulation.impl.processor.SimulationProcessorImpl
import com.calmperson.simulation.native_ops.impl.CellStateCounterImpl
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
        offRenderGlContextExecutor: OffRenderGlContextExecutor,
        glObjectAllocator: GlObjectAllocator
    ): SimulationManager {
        return SimulationManagerImpl(
            repository = SimulationRepository(),
            simulationProcessor = SimulationProcessorImpl(
                glContextExecutor = offRenderGlContextExecutor,
                glObjectAllocator = glObjectAllocator,
                cellSateCounter = CellStateCounterImpl()
            ),
            spatialGridTripleBufferFactory = SpatialGridTripleBufferFactoryImpl(
                glContextExecutor = offRenderGlContextExecutor,
                glObjectAllocator = glObjectAllocator
            ),
            spatialGridInputBufferTripleBufferFactory = SpatialGridInputBufferTripleBufferFactoryImpl()
        )
    }

    @Singleton
    @Provides
    public fun provideSimulationBoundsManager(): SimulationBoundsManager {
        return SimulationBoundsManagerImpl(
            repository = SimulationBoundsRepository(),
            aabbTreeTripleBuffer = AABBTreeTripleBuffer()
        )
    }

    @Singleton
    @Provides
    public fun ruleBuilder(): RuleBuilder {
        return RuleBuilderImpl()
    }

    @Singleton
    @Provides
    public fun provideGlObjectAllocator(): GlObjectAllocator {
        return GlObjectAllocatorImpl()
    }

    @Singleton
    @Provides
    public fun provideOffRenderGlContextExecutor(): OffRenderGlContextExecutor {
        return OffRenderGlContextExecutorImpl("OffRenderThread")
    }

    @Singleton
    @Provides
    public fun provideOnRenderGlContextExecutor(): OnRenderGlContextExecutor {
        return OnRenderGlContextExecutorImpl("OnRenderThread")
    }

    @Singleton
    @Provides
    public fun provideRenderThread(
        glContextExecutor: OnRenderGlContextExecutor,
        glObjectAllocator: GlObjectAllocator,
        simulationProvider: SimulationManager,
        simulationBoundsProvider: SimulationBoundsManager
    ): RenderThread {
        return RenderThreadImpl(
            glContextExecutor = glContextExecutor,
            glObjectAllocator = glObjectAllocator,
            orthographicCamera = OrthographicCameraImpl(),
            debugInfoCamera = OrthographicCameraImpl(),
            textBuilder = TextBuilderImpl(),
            simulationProvider = simulationProvider,
            simulationBoundsProvider = simulationBoundsProvider,
        )
    }

}