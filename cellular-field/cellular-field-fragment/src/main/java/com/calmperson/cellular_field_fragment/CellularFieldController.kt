package com.calmperson.cellular_field_fragment

import android.util.Log
import android.view.SurfaceHolder
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.coroutine_scope.OffRenderGlContextScope
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.OffRenderGlContext
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.off_render_processor.OffRenderProcessor
import com.calmperson.factory.api.CellularEngineFactory
import com.calmperson.layout.api.SpatialGridBounds
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.render.api.RenderThread
import com.calmperson.rule.Rule
import com.calmperson.rule.RuleBuilder
import com.calmperson.simulation.api.SimulationRuntimeController
import com.calmperson.simulation.impl.SimulationRuntimeControllerImpl
import com.calmperson.spatial_grid.api.InitialContent
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class CellularFieldController(
    private val fragmentViewModel: CellularFieldFragmentViewModel,
    private val cellularEngineFactory: CellularEngineFactory,
) {

    private class CellularFieldControllerCoroutineScope : CoroutineScope {
        private val job = SupervisorJob()
        override val coroutineContext = Dispatchers.Main + job

        fun release() {
            job.cancel()
        }

    }

    companion object {
        private val TAG = CellularFieldFragment::class.simpleName
        val DEFAULT_TILE_SIZE = TileSize(256)
    }

    val simulationRuntimeController: SimulationRuntimeController?
        get() = _simulationRuntimeController
    val coroutineScope: CoroutineScope?
        get() = _coroutineScope

    private var onRenderGlContext: OnRenderGlContext? = null
    private var offRenderGlContext: OffRenderGlContext? = null
    private var onRenderGlContextScope: OnRenderGlContextScope? = null
    private var offRenderGlContextScope: OffRenderGlContextScope? = null

    private var offRenderProcessor: OffRenderProcessor? = null


    private var spatialGridManager: SpatialGridManager? = null
    private var spatialGridBoundsManager: SpatialGridBoundsManager? = null

    private var renderThread: RenderThread? = null

    private var _simulationRuntimeController: SimulationRuntimeControllerImpl? = null

    private var _coroutineScope: CellularFieldControllerCoroutineScope? = null


    fun onSurfaceCreated(holder: SurfaceHolder) {
        onRenderGlContextScope = cellularEngineFactory.createOnRenderGlContextScope()
        offRenderGlContextScope = cellularEngineFactory.createOffRenderGlContextScope()

        onRenderGlContext = cellularEngineFactory.createOnRenderGlContext()
        offRenderGlContext = cellularEngineFactory.createOffRenderGlContext()

        offRenderProcessor = cellularEngineFactory.createOffRenderProcessor(
            offRenderGlContextScope = offRenderGlContextScope!!
        )

        spatialGridManager = cellularEngineFactory.createSpatialGridManager(
            offRenderProcessor = offRenderProcessor!!,
        )

        spatialGridBoundsManager = cellularEngineFactory.createSpatialGridBoundsManager()

        renderThread = cellularEngineFactory.createRenderThread(
            onRenderGlContext = onRenderGlContext!!,
            onRenderGlContextScope = onRenderGlContextScope!!,
            spatialGridManager = spatialGridManager!!,
            spatialGridBoundsManager = spatialGridBoundsManager!!
        )

        _simulationRuntimeController = SimulationRuntimeControllerImpl(
            offRenderProcessor = offRenderProcessor!!,
            spatialGridManager = spatialGridManager!!,
            simulationManager = fragmentViewModel.simulationManager
        )

        runBlocking {
            onRenderGlContextScope!!.launch { onRenderGlContext!!.initialize(holder.surface) }.join()
            offRenderGlContextScope!!.launch { offRenderGlContext!!.initialize(onRenderGlContext!!) }.join()
        }

        offRenderGlContextScope!!.launch { load_test_data() }

        renderThread!!.start()

        _coroutineScope = CellularFieldControllerCoroutineScope()
    }

    fun onSurfaceDestroyed() {
        runBlocking {
            onRenderGlContextScope?.launch {
                renderThread?.release()
            }?.join()
            offRenderGlContextScope?.launch {
                offRenderProcessor?.release()
                spatialGridManager?.release()
            }?.join()

            spatialGridBoundsManager?.release()

            offRenderGlContextScope?.launch { offRenderGlContext?.destroy() }?.join()
            onRenderGlContextScope?.launch { onRenderGlContext?.destroy() }?.join()
        }

        offRenderGlContextScope?.release()
        onRenderGlContextScope?.release()

        _coroutineScope?.release()

        onRenderGlContext = null
        offRenderGlContext = null
        onRenderGlContextScope = null
        offRenderGlContextScope = null
        offRenderProcessor = null
        spatialGridManager = null
        spatialGridBoundsManager = null
        renderThread = null
        _simulationRuntimeController = null
        _coroutineScope = null
    }

    fun onSurfaceChanged(width: Int, height: Int) {
        onRenderGlContextScope?.launch {
            renderThread?.resize(width, height)
        }
    }

    suspend fun scaleCameraZoom(scaleFactor: Float) {
        renderThread?.zoom(scaleFactor)
    }

    suspend fun moveCamera(deltaX: Float, deltaY: Float) {
        renderThread?.move(deltaX, deltaY)
    }

    suspend fun moveCameraTo(tileX: Int, tileY: Int) {
        val x = DEFAULT_TILE_SIZE.sizeInUnits(tileX)
        val y = DEFAULT_TILE_SIZE.sizeInUnits(tileY)
        renderThread?.moveTo(x, y)
    }

    suspend fun screenToWorld(screenX: Float, screenY: Float): Pair<Float, Float>? {
        return renderThread?.screenToWorld(screenX, screenY)
    }

    suspend fun getCameraZoom(): Float? {
        return renderThread?.getZoom()
    }


    suspend fun createSpatialGrid(
        id: Long,
        x: Int, y: Int,
        w: Int, h: Int,
        initialContent: InitialContent
    ) {
        val widthInTiles = DEFAULT_TILE_SIZE.sizeInTiles(w)
        val heightInTiles = DEFAULT_TILE_SIZE.sizeInTiles(h)

        spatialGridManager?.create(
            id = id,
            tileSize = DEFAULT_TILE_SIZE,
            widthInTiles = widthInTiles,
            heightInTiles = heightInTiles,
            initialContent = initialContent
        )

        spatialGridBoundsManager?.create(
            id = id,
            x = x shr DEFAULT_TILE_SIZE.log2,
            y = y shr DEFAULT_TILE_SIZE.log2,
            height = widthInTiles,
            width = heightInTiles
        )
    }

    suspend fun moveSpatialGrid(id: Long, x: Int, y: Int) {
        val tileX: Int = x shr DEFAULT_TILE_SIZE.log2
        val tileY: Int = y shr DEFAULT_TILE_SIZE.log2

        spatialGridBoundsManager?.move(id, tileX, tileY)
    }

    suspend fun getSpatialGridAt(x: Int, y: Int): SpatialGridInstance? {
        val tileX: Int = x shr DEFAULT_TILE_SIZE.log2
        val tileY: Int = y shr DEFAULT_TILE_SIZE.log2

        return spatialGridBoundsManager?.get(tileX, tileY)?.let { bounds ->
            spatialGridManager?.get(bounds.id)
        }
    }

    suspend fun getSpatialGrid(id: Long): SpatialGridInstance? {
        return spatialGridBoundsManager?.get(id)?.let { bounds ->
            spatialGridManager?.get(bounds.id)
        }
    }

    suspend fun getSpatialGridBounds(id: Long): SpatialGridBounds? {
        return spatialGridBoundsManager?.get(id)
    }

    suspend fun putCells(x: Int, y: Int) {
        val cellStateId = fragmentViewModel.drawModeCellStatePickerValue.value.first.toUByte()
        val radius = fragmentViewModel.drawModeCellBrushSize.value.toInt()

        val tileX: Int = x shr DEFAULT_TILE_SIZE.log2
        val tileY: Int = y shr DEFAULT_TILE_SIZE.log2
        val bounds = spatialGridBoundsManager?.get(tileX, tileY)
        if (bounds == null) {
            Log.e(TAG, "No spatial grid found at x=$x, y=$y.")
            return
        }

        val normX = x - (bounds.minX shl DEFAULT_TILE_SIZE.log2)
        val normY = y - (bounds.minY shl DEFAULT_TILE_SIZE.log2)

        spatialGridManager?.putCells(
            id = bounds.id,
            centerX = normX,
            centerY = normY,
            cellStateId = cellStateId,
            radius = radius
        )
    }

    suspend fun applyInputBuffer(id: Long) {
        spatialGridManager?.get(id)?.let { bounds ->
            spatialGridManager?.applyInputBuffer(bounds.id)
        }
    }

    suspend fun requestByteBuffer(id: Long): ByteArray? {
        return spatialGridManager?.toByteArray(id)
    }

    fun getCellStateColorTable(id: Long): List<android.graphics.Color> {
        return spatialGridManager?.get(id)?.cellStateColorTable?.getColors()?.map { color ->
            android.graphics.Color.valueOf(color.r, color.g, color.b, color.a)
        } ?: emptyList()
    }

    fun scaleOffRenderProcessorFrequency(scaleFactor: Float)  {
        offRenderGlContextScope?.launch {
            offRenderProcessor?.scaleDelay(scaleFactor)
        }
    }

    private suspend fun load_test_data() {
        /*
        val rule = RuleBuilder.withSelf().and(1).isEquals(
            arg = 1,
            thenBranch = RuleBuilder.countNeighbors().isIn(
                array = byteArrayOf(2, 3),
                thenBranch = RuleBuilder.returns(1),
                elseBranch = RuleBuilder.returns(0)
            ),
            elseBranch = RuleBuilder.withSelf().and(1).isEquals(
                arg = 0,
                thenBranch = RuleBuilder.countNeighbors().isEquals(
                    arg = 3,
                    thenBranch = RuleBuilder.returns(1),
                    elseBranch = RuleBuilder.returns(0)
                ),
                elseBranch = RuleBuilder.returns(0)
            )
        ).build() // Game of Life

         */

        val rule = RuleBuilder.countNeighbors().plusSelf().isIn(
            array = byteArrayOf(0, 1, 2, 3, 5),
            thenBranch = RuleBuilder.withSelf().shl(1).or(0),
            elseBranch = RuleBuilder.countNeighbors().plusSelf().isIn(
                array = byteArrayOf(4, 6, 7, 8, 9),
                thenBranch = RuleBuilder.withSelf().shl(1).or(1),
                elseBranch = RuleBuilder.returns(1)
            )
        ).build() // Vote

        val simulationFactory: suspend (Int, Int, Int, Int, InitialContent, Rule, String) -> (Long) = { x, y, w, h, initialContent, rule, name ->
            val id = fragmentViewModel.createSimulation(rule, name)
            createSpatialGrid(id, x, y, w, h, initialContent)
            val spatialGridInstance = spatialGridManager!!.get(id)!!
            spatialGridInstance.cellStateColorTable.fillWith(
                start = Color.rgba8888ToColor(0x00afb9ff.toInt()),
                end = Color.rgba8888ToColor(0x03045eff.toInt())
            )
            spatialGridInstance.cellStateColorTable.edit(1u, Color.WHITE)
            //spatialGridInstance.cellStateColorTable.edit(255u, Color.TRANSPARENT)
            id
        }

        val id1 = simulationFactory(0, 0, 2046, 2046, InitialContent.RANDOM, rule, "Simulation №1")
        val simulation = fragmentViewModel.getSimulation(id1)!!
        /*
        simulation.statisticsBroadcast.subscribe { genNumber, currGenDur, avgGenDur ->
            Log.i(
                TAG,
                "Gen number: ${genNumber}, " +
                        "Curr gen duration: $currGenDur ms, " +
                        "Avg gen duration: $avgGenDur ms."
            )
        }

         */

        val id2 = simulationFactory(0, 0, 2046, 2046, InitialContent.RANDOM, rule, "Simulation №2")
        //val id3 = simulationFactory(200, 200, 2046, 2046, InitialContent.RANDOM, rule, "Simulation №3")
        //val id4 = simulationFactory(200, 200, 2046, 2046, InitialContent.RANDOM, rule, "Simulation №4")
        //val id5 = simulationFactory(200, 200, 2046, 2046, InitialContent.RANDOM, rule, "Simulation №5")
        //val id7 = simulationFactory(200, 200, 2046, 2046, InitialContent.RANDOM, rule, "Simulation №6")
        //val id8 = simulationFactory(200, 200, 2046, 2046, InitialContent.RANDOM, rule, "Simulation №7")



        /*
        val id2 = simulationFactory(0, 0, 128, 128, InitialContent.RANDOM, rule, "Simulation №8")
        val id3 = simulationFactory(200, 200, 128, 128, InitialContent.RANDOM, rule, "Simulation №9")
        val id4 = simulationFactory(-200, -200, 128, 128, InitialContent.RANDOM, rule, "Simulation №10")
        val id5 = simulationFactory(200, -200, 128 * 2, 128 * 2, InitialContent.RANDOM, rule, "Simulation №11")
        val id6 = simulationFactory(400, 400, 128, 128, InitialContent.RANDOM, rule, "Simulation №12")
        val id7 = simulationFactory(1, 0, 128, 128, InitialContent.RANDOM, rule, "Simulation №13")
        val id8 = simulationFactory(1500, 1500, 1000, 1000, InitialContent.RANDOM, rule, "Simulation №14")
        val id9 = simulationFactory(1500, 1500, 1000, 1000, InitialContent.RANDOM, rule, "Simulation №15")
        val id10 = simulationFactory(1500, 1500, 1128, 1128, InitialContent.RANDOM, rule, "Simulation №16")
        val id11 = simulationFactory(1500, 1500, 128 * 2, 128 * 2, InitialContent.RANDOM, rule, "Simulation №17")
        val id12 = simulationFactory(-1500, 1500, 700, 700, InitialContent.RANDOM, rule, "Simulation №18")
        val id13 = simulationFactory(-1128, 1128, 1128, 1128, InitialContent.RANDOM, rule, "Simulation №19")
        val id14 = simulationFactory(5, 0, 1128, 1128, InitialContent.RANDOM, rule, "Simulation №20")
        val id15 = simulationFactory(-1128, 0, 1128, 1128, InitialContent.RANDOM, rule, "Simulation №21")
        val id16 = simulationFactory(1, 1, 128 * 2, 128 * 2, InitialContent.RANDOM, rule, "Simulation №22")
        val id17 = simulationFactory(0, 0, 128, 128, InitialContent.RANDOM, rule, "Simulation №23")

         */



    }
}