package com.calmperson.simulation.impl.simulation

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.local_storage.api.file.FileReader
import com.calmperson.local_storage.api.file.FileWriter
import com.calmperson.simulation.api.simulation.SimulationManager
import com.calmperson.simulation.impl.processor.SimulationProcessorImpl
import com.calmperson.simulation.impl.spatial_grid.SpatialGridTripleBufferFactoryImpl
import com.calmperson.simulation.impl.spatial_grid.input_buffer.SpatialGridInputBufferTripleBufferFactoryImpl
import com.calmperson.simulation.native_ops.api.CellStateCounter

object SimulationManagerFactory {

    fun create(
        offRenderGlContextExecutor: OffRenderGlContextExecutor,
        glObjectAllocator: GlObjectAllocator,
        cellStateCounter: CellStateCounter,
        fileReader: FileReader,
        fileWriter: FileWriter
    ): SimulationManager {
      return SimulationManagerImpl(
          repository = SimulationLocalRepository(
              fileReader = fileReader,
              fileWriter = fileWriter
          ),
          simulationProcessor = SimulationProcessorImpl(
              offRenderGlContextExecutor = offRenderGlContextExecutor,
              glObjectAllocator = glObjectAllocator,
              cellStateCounter = cellStateCounter
          ),
          spatialGridTripleBufferFactory = SpatialGridTripleBufferFactoryImpl(
              glObjectAllocator = glObjectAllocator
          ),
          spatialGridInputBufferTripleBufferFactory = SpatialGridInputBufferTripleBufferFactoryImpl(),
          glObjectAllocator = glObjectAllocator
      )
    }

}