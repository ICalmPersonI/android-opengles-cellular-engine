package com.calmperson.di


import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.impl.gl.allocator.GlObjectAllocatorImpl
import com.calmperson.impl.gl.camera.OrthographicCameraImpl
import com.calmperson.impl.gl.executor.OffRenderGlContextExecutorImpl
import com.calmperson.impl.gl.executor.OnRenderGlContextExecutorImpl
import com.calmperson.layout.api.SimulationBoundsManager
import com.calmperson.layout.dynamic_tree.impl.DynamicTreeImpl
import com.calmperson.layout.dynamic_tree.impl.PlacementResolverImpl
import com.calmperson.layout.impl.simulation_bounds.SimulationBoundsManagerFactory
import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.local_storage.impl.FileReaderImpl
import com.calmperson.local_storage.impl.FileWriterImpl
import com.calmperson.render.RenderThreadImpl
import com.calmperson.render.api.RenderThread
import com.calmperson.render.native_ops.impl.TextBuilderImpl
import com.calmperson.rule.api.RuleBuilder
import com.calmperson.rule.impl.RuleBuilderImpl
import com.calmperson.simulation.api.simulation.SimulationManager
import com.calmperson.simulation.impl.simulation.SimulationManagerFactory
import com.calmperson.simulation.statistics_broadcast.impl.CellIdCounterImpl
import com.calmperson.simulation.statistics_broadcast.impl.SimulationStatisticsBroadcastFactoryImpl
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.impl.manager.SpatialGridManagerFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class CellularEngineModule {

    @Singleton
    @Provides
    fun provideSimulationManager(
        spatialGridManager: SpatialGridManager,
        simulationBoundsManager: SimulationBoundsManager
    ): SimulationManager {
        return SimulationManagerFactory.create(
            simulationBoundsManager = simulationBoundsManager,
            spatialGridManager = spatialGridManager,
            simulationStatisticsBroadcastFactory = SimulationStatisticsBroadcastFactoryImpl

        )
    }

    @Singleton
    @Provides
    fun provideSimulationBoundsManager(
        fileReader: FileReader,
        fileWriter: FileWriter
    ): SimulationBoundsManager {
        return SimulationBoundsManagerFactory.create(
            dynamicTree = DynamicTreeImpl(),
            placementResolver = PlacementResolverImpl(),
            fileReader = fileReader,
            fileWriter = fileWriter
        )
    }

    @Singleton
    @Provides
    fun provideSpatialGridController(
        offRenderGlContextExecutor: OffRenderGlContextExecutor,
        glObjectAllocator: GlObjectAllocator,
        fileReader: FileReader,
        fileWriter: FileWriter
    ): SpatialGridManager {
        return SpatialGridManagerFactory.create(
            offRenderGlContextExecutor = offRenderGlContextExecutor,
            glObjectAllocator = glObjectAllocator,
            fileReader = fileReader,
            fileWriter = fileWriter,
            cellIdCounter = CellIdCounterImpl()
        )
    }

    @Singleton
    @Provides
    fun ruleBuilder(): RuleBuilder {
        return RuleBuilderImpl()
    }

    @Singleton
    @Provides
    fun provideGlObjectAllocator(): GlObjectAllocator {
        return GlObjectAllocatorImpl()
    }

    @Singleton
    @Provides
    fun provideOffRenderGlContextExecutor(): OffRenderGlContextExecutor {
        return OffRenderGlContextExecutorImpl("OffRenderThread")
    }

    @Singleton
    @Provides
    fun provideOnRenderGlContextExecutor(): OnRenderGlContextExecutor {
        return OnRenderGlContextExecutorImpl("OnRenderThread")
    }

    @Singleton
    @Provides
    fun provideFileWriter(): FileWriter {
        return FileWriterImpl()
    }

    @Singleton
    @Provides
    fun provideFileReader(): FileReader {
        return FileReaderImpl()
    }

    @Singleton
    @Provides
    fun provideRenderThread(
        glContextExecutor: OnRenderGlContextExecutor,
        glObjectAllocator: GlObjectAllocator,
        simulationManager: SimulationManager
    ): RenderThread {
        return RenderThreadImpl(
            glContextExecutor = glContextExecutor,
            glObjectAllocator = glObjectAllocator,
            orthographicCamera = OrthographicCameraImpl(),
            debugInfoCamera = OrthographicCameraImpl(),
            textBuilder = TextBuilderImpl(),
            simulationProvider = simulationManager,
        )
    }

}