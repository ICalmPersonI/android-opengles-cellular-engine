package com.calmperson.cellular_field_fragment

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.GlContextStatus
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.cellular_engine.dependencies.CellularFieldRendererCreator
import com.calmperson.cellular_engine.dependencies.SpatialGridManagerCreator
import com.calmperson.gl.session.api.GlSessionModule
import com.calmperson.renderer.api.CellularFieldRenderer
import com.calmperson.rule_registry.rule_manager.api.RuleRepository
import com.calmperson.simulation.api.SimulationRuntimeController
import com.calmperson.simulation.api.state.SimulationStateStorage
import com.calmperson.simulation.impl.SimulationRuntimeControllerImpl
import com.calmperson.spatial_grid.api.SpatialGridContent
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileArray
import kotlinx.coroutines.flow.MutableSharedFlow

class CellularFieldGlSessionModule(
    private val spatialGridManagerFactory: SpatialGridManagerCreator,
    private val cellularFieldRendererFactory: CellularFieldRendererCreator,
    private val simulationStateStorage: SimulationStateStorage,
    private val ruleManager: RuleRepository,
    private val spatialGridSize: TileArray
) : GlSessionModule {

    private var spatialGridManager: SpatialGridManager? = null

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
        contextStatusSharedFlow: MutableSharedFlow<GlContextStatus>
    ) {
        spatialGridManager = spatialGridManagerFactory.create(
            offRenderProcessor = offRenderProcessor,
            deferredDeletionQueue = onRenderGlContextScope.deferredDeletionQueue,
            spatialGridSize = spatialGridSize
        )
        spatialGridManager!!.fillWith(SpatialGridContent.RANDOM)

        _cellularFieldRenderer = cellularFieldRendererFactory.create(
            onRenderGlContext = onRenderGlContext,
            onRenderGlContextScope = onRenderGlContextScope,
            spatialGridManager = spatialGridManager!!,
            contextStatusSharedFlow = contextStatusSharedFlow
        )

        _simulationRuntimeController = SimulationRuntimeControllerImpl(
            spatialGridManager = spatialGridManager!!,
            simulationStateStorage = simulationStateStorage,
            ruleRepository = ruleManager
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

        spatialGridManager = null
        _cellularFieldRenderer = null
    }

}