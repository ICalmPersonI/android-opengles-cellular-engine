package com.calmperson.cellular_field_fragment

import com.calmperson.api.gl.coroutine_scope.GlContextScopeFactory
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.GlContextFactory
import com.calmperson.api.gl.off_render_processor.OffRenderProcessorFactory
import com.calmperson.api.gl.session.GlSession
import com.calmperson.factory.api.CellularEngineFactory
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.renderer.api.CellularFieldRenderer
import com.calmperson.simulation.api.SimulationManager
import com.calmperson.simulation.api.SimulationRuntimeController
import com.calmperson.simulation.impl.SimulationRuntimeControllerImpl
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class CellularFieldGlSession(
    glContextFactory: GlContextFactory,
    glContextScopeFactory: GlContextScopeFactory,
    offRenderProcessorFactory: OffRenderProcessorFactory,
    private val cellularEngineFactory: CellularEngineFactory,
    private val simulationManager: SimulationManager,
) : GlSession(glContextFactory, glContextScopeFactory, offRenderProcessorFactory) {

    private var spatialGridManager: SpatialGridManager? = null
    private var spatialGridBoundsManager: SpatialGridBoundsManager? = null

    private var _cellularFieldRenderer: CellularFieldRenderer? = null
    private var _simulationRuntimeController: SimulationRuntimeController? = null

    /**
     * Use only when method call ordering must be preserved in [onRenderGlContextScope].
     * Otherwise, use [coroutineScope].
     *
     * This is required because calls from different coroutines (e.g. Flow collectors) are not guaranteed
     * to execute sequentially, which may lead to accessing a [onRenderGlContext]-bound object before it has been created or initialized.
     */
    val onRenderCoroutineScope: OnRenderGlContextScope
        get() = onRenderGlContextScope

    /**
     * Use only when method call ordering must be preserved in [offRenderGlContextScope].
     * Otherwise, use [coroutineScope].
     *
     * This is required because calls from different coroutines (e.g. Flow collectors) are not guaranteed
     * to execute sequentially, which may lead to accessing a [offRenderGlContext]-bound object before it has been created or initialized.
     */
    val offRenderCoroutineScope: OffRenderGlContextScope
        get() = offRenderGlContextScope


    val cellularFieldRenderer: CellularFieldRenderer
        get() = _cellularFieldRenderer ?: throw IllegalStateException()
    val simulationRuntimeController: SimulationRuntimeController
        get() = _simulationRuntimeController ?: throw IllegalStateException()


    companion object {
        private val TAG = CellularFieldGlSession::class.simpleName
        val DEFAULT_TILE_SIZE = TileSize(256)
    }


    override fun onCreate(surface: Any) {
        super.onCreate(surface)

        spatialGridManager = cellularEngineFactory.createSpatialGridManager(
            offRenderProcessor = offRenderProcessor
        )

        spatialGridBoundsManager = cellularEngineFactory.createSpatialGridBoundsManager()

        _cellularFieldRenderer = cellularEngineFactory.createRenderThread(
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
            simulationManager = simulationManager,
            tileSize = DEFAULT_TILE_SIZE
        )

        _cellularFieldRenderer!!.start()
    }

    override fun onDestroy() {
        runBlocking {
            releaseOffRenderProcessor()
            onRenderGlContextScope.launch { _cellularFieldRenderer?.release() }.join()
            offRenderGlContextScope.launch { spatialGridManager?.release() }.join()
            spatialGridBoundsManager?.release()
        }
        
        spatialGridManager = null
        spatialGridBoundsManager = null
        _cellularFieldRenderer = null
        
        super.onDestroy()
    }

    fun onSurfaceChanged(width: Int, height: Int) {
        onRenderCoroutineScope.launch {
            _cellularFieldRenderer?.resize(width, height)
        }
    }

    suspend fun scaleOffRenderProcessorFrequency(scaleFactor: Float)  {
        offRenderProcessor.scaleDelay(scaleFactor)
    }

    
}