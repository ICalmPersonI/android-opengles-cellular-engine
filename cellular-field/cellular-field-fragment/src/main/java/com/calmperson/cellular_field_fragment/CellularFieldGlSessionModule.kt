package com.calmperson.cellular_field_fragment

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.context.GlContextStatus
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.cellular_engine.dependencies.CellularFieldRendererCreator
import com.calmperson.cellular_engine.dependencies.SpatialGridBoundsManagerCreator
import com.calmperson.cellular_engine.dependencies.SpatialGridManagerCreator
import com.calmperson.gl.session.api.GlSessionModule
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.renderer.api.CellularFieldRenderer
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.simulation.api.data.SimulationRepository
import com.calmperson.simulation.api.SimulationRuntimeController
import com.calmperson.simulation.api.state.SimulationStateStorage
import com.calmperson.simulation.api.statistics.SimulationStatisticsManager
import com.calmperson.simulation.impl.SimulationRuntimeControllerImpl
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlinx.coroutines.flow.MutableSharedFlow

class CellularFieldGlSessionModule(
    private val spatialGridManagerFactory: SpatialGridManagerCreator,
    private val spatialGridBoundsManagerFactory: SpatialGridBoundsManagerCreator,
    private val simulationStatisticsManager: SimulationStatisticsManager,
    private val cellularFieldRendererFactory: CellularFieldRendererCreator,
    private val simulationRepository: SimulationRepository,
    private val simulationStateStorage: SimulationStateStorage,
    private val ruleManager: RuleRepository
) : GlSessionModule {

    companion object {
        val DEFAULT_TILE_SIZE = TileSize(256)
    }

    private var spatialGridManager: SpatialGridManager? = null
    private var spatialGridBoundsManager: SpatialGridBoundsManager? = null

    private var _cellularFieldRenderer: CellularFieldRenderer? = null
    private var _simulationRuntimeController: SimulationRuntimeController? = null

    val cellularFieldRenderer: CellularFieldRenderer
        get() = _cellularFieldRenderer ?: throw IllegalStateException()
    val simulationRuntimeController: SimulationRuntimeController
        get() = _simulationRuntimeController ?: throw IllegalStateException()

    override suspend fun create(
        onRenderGlContext: OnRenderGlContext,
        offRenderGlContext: OffRenderGlContext,
        onRenderGlContextScope: OnRenderGlContextScope,
        offRenderGlContextScope: OffRenderGlContextScope,
        offRenderProcessor: OffRenderProcessor,
        deferredDeletionQueue: DeferredDeletionQueue,
        contextStatusSharedFlow: MutableSharedFlow<GlContextStatus>
    ) {
        spatialGridManager = spatialGridManagerFactory.create(
            offRenderProcessor = offRenderProcessor,
            deferredDeletionQueue = deferredDeletionQueue
        )

        spatialGridBoundsManager = spatialGridBoundsManagerFactory.create()

        _cellularFieldRenderer = cellularFieldRendererFactory.create(
            onRenderGlContext = onRenderGlContext,
            onRenderGlContextScope = onRenderGlContextScope,
            deferredDeletionQueue = deferredDeletionQueue,
            spatialGridManager = spatialGridManager!!,
            spatialGridBoundsManager = spatialGridBoundsManager!!,
            tileSize = DEFAULT_TILE_SIZE,
            contextStatusSharedFlow = contextStatusSharedFlow
        )

        _simulationRuntimeController = SimulationRuntimeControllerImpl(
            offRenderProcessor = offRenderProcessor,
            spatialGridManager = spatialGridManager!!,
            spatialGridBoundsManager = spatialGridBoundsManager!!,
            simulationStatisticsManager = simulationStatisticsManager,
            simulationRepository = simulationRepository,
            simulationStateStorage = simulationStateStorage,
            ruleManager = ruleManager,
            tileSize = DEFAULT_TILE_SIZE
        )

    }

    override suspend fun destroy(
        onRenderGlContextScope: OnRenderGlContextScope,
        offRenderGlContextScope: OffRenderGlContextScope
    ) {
        // Objects outside the GL module are responsible for managing ownership of their GL resources.
        // During release, they must shut down all active queues in OffRenderProcessor and enqueue their GL objects
        // into DeferredDeletionQueue. The queue will be flushed later by CellularFieldRenderer.

        // This call is executed from onRenderGlContextScope because release() waits for OffRenderProcessor,
        // which operates on offRenderGlContextScope, to complete its shutdown before returning.
        spatialGridManager?.release()?.await()

        // It is now safe to release CellularFieldRenderer because it performs the final DeferredDeletionQueue flush.
        // At this point, the queue should contain all GL objects created outside of CellularFieldRenderer.
        _cellularFieldRenderer?.release()

        spatialGridBoundsManager?.release()

        spatialGridManager = null
        spatialGridBoundsManager = null
        _cellularFieldRenderer = null
    }

}