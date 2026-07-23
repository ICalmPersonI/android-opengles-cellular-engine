package com.calmperson.cellular_field_fragment

import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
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
import kotlinx.coroutines.withContext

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
        offRenderProcessor: OffRenderProcessor

    ) {
        spatialGridManager = spatialGridManagerFactory.create(
            offRenderProcessor = offRenderProcessor,
            offRenderGlContextScope = offRenderGlContextScope
        )

        spatialGridBoundsManager = spatialGridBoundsManagerFactory.create()

        _cellularFieldRenderer = cellularFieldRendererFactory.create(
            onRenderGlContext = onRenderGlContext,
            onRenderGlContextScope = onRenderGlContextScope,
            spatialGridManager = spatialGridManager!!,
            spatialGridBoundsManager = spatialGridBoundsManager!!,
            tileSize = DEFAULT_TILE_SIZE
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
        withContext(onRenderGlContextScope.coroutineContext) { _cellularFieldRenderer?.release() }
        withContext(offRenderGlContextScope.coroutineContext) { spatialGridManager?.release() }
        spatialGridBoundsManager?.release()

        spatialGridManager = null
        spatialGridBoundsManager = null
        _cellularFieldRenderer = null
    }

}