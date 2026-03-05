package com.calmperson.cellular_field_fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.SurfaceHolder
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.coroutineScope
import com.calmperson.api.gl.color.Color
import com.calmperson.api.gl.executor.OffRenderGlContextExecutor
import com.calmperson.api.gl.executor.OnRenderGlContextExecutor
import com.calmperson.cellular_field_fragment.arc_fab_menu.FieldInteractionArcFabMenu
import com.calmperson.cellular_field_fragment.arc_fab_menu.ToolsArcFabMenu
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import com.calmperson.layout.api.SpatialGridBoundsManager
import com.calmperson.render.api.RenderThread
import com.calmperson.rule.Rule
import com.calmperson.rule.RuleBuilder
import com.calmperson.spatial_grid.api.InitialContent
import com.calmperson.spatial_grid.api.SpatialGridInstance
import com.calmperson.spatial_grid.api.SpatialGridManager
import com.calmperson.spatial_grid.api.tile.TileSize
import dagger.Lazy
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class CellularFieldFragment : Fragment(), SurfaceHolder.Callback, View.OnTouchListener {

    companion object {
        private val TAG = CellularFieldFragment::class.simpleName
        private val DEFAULT_TILE_SIZE = TileSize(256)
    }

    @Inject
    lateinit var onRenderGlContextExecutor: OnRenderGlContextExecutor
    @Inject
    lateinit var offRenderGlContextExecutor: OffRenderGlContextExecutor
    @Inject
    lateinit var renderThread: Lazy<RenderThread>

    @Inject
    lateinit var spatialGridManager: SpatialGridManager
    @Inject
    lateinit var spatialGridBoundsManager: SpatialGridBoundsManager

    private val viewModel: CellularFieldFragmentViewModel by viewModels()

    private lateinit var fieldInteractionMenu: FieldInteractionArcFabMenu
    private lateinit var toolsArcFabMenu: ToolsArcFabMenu

    private lateinit var binding: CellularFieldFragmentBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = CellularFieldFragmentBinding.inflate(inflater, container, false)
        binding.surfaceView?.holder?.addCallback(this)

        fieldInteractionMenu = FieldInteractionArcFabMenu(
            fragment = this,
            arcFabMenu = binding.fieldInteractionArcFabMenu,
            viewModel = viewModel
        )
        toolsArcFabMenu = ToolsArcFabMenu(
            fragment = this,
            binding = binding,
            viewModel = viewModel
        ).also { it.observeIsRunning.invoke() }

        binding.cellBrushSizeSlider.setOnValueChangeListener { value ->
            viewModel.cellBrushSize = value.toInt()
        }
        binding.updateRateSlider.setOnValueChangeListener { value ->
            //viewModel.scaleUpdateRate(value.toInt())
        }

        return binding.root
    }


    @SuppressLint("ClickableViewAccessibility")
    override fun surfaceCreated(holder: SurfaceHolder) {
        onRenderGlContextExecutor.initialize(holder.surface)
        offRenderGlContextExecutor.initialize(onRenderGlContextExecutor.glContext)

        offRenderGlContextExecutor.run { load_test_data() }

        renderThread.get().start()

        binding.surfaceView.setOnTouchListener(this)
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        offRenderGlContextExecutor.run {
            renderThread.get().resize(width, height)
        }
    }

    override fun surfaceDestroyed(p0: SurfaceHolder) {
        Log.e(TAG, "surfaceDestroyed")
        offRenderGlContextExecutor.run {
            renderThread.get().destroy()
            spatialGridManager.dispose()
            spatialGridBoundsManager.dispose()
        }
    }

    suspend fun createSpatialGrid(
        id: Long,
        x: Int, y: Int,
        w: Int, h: Int,
        initialContent: InitialContent
    ) {
        val widthInTiles = DEFAULT_TILE_SIZE.sizeInTiles(w)
        val heightInTiles = DEFAULT_TILE_SIZE.sizeInTiles(h)

        spatialGridManager.create(
            id = id,
            tileSize = DEFAULT_TILE_SIZE,
            widthInTiles = widthInTiles,
            heightInTiles = heightInTiles,
            initialContent = initialContent
        )

        spatialGridBoundsManager.create(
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

        spatialGridBoundsManager.move(id, tileX, tileY)
    }

    suspend fun getSpatialGridAt(x: Int, y: Int): SpatialGridInstance? {
        val tileX: Int = x shr DEFAULT_TILE_SIZE.log2
        val tileY: Int = y shr DEFAULT_TILE_SIZE.log2

        return spatialGridBoundsManager.get(tileX, tileY)?.let { bounds ->
            spatialGridManager.get(bounds.id)
        }
    }

    suspend fun startRuleComputing(id: Long) {
        val simulation = viewModel.getSimulation(id)
        if (simulation == null) {
            Log.e(TAG, "Unable to start: simulation with id $id was not found.")
            return
        }
        spatialGridManager.startRepeatableComputeTask(
            id = id,
            fragmentShader = simulation.rule.fragmentShader,
            tileSize = DEFAULT_TILE_SIZE,
        ) { duration ->
            viewModel.updateStatistic(id, duration.toInt())
        }
    }

    suspend fun stopRuleComputing(id: Long) {
        spatialGridManager.stopRepeatableTask(id)
    }

    suspend fun isRuleComputing(id: Long): Boolean {
        return spatialGridManager.isRepeatableTaskActive(id)
    }

    suspend fun putCells(x: Int, y: Int) {
        val cellStateId = viewModel.cellBrushState
        val radius = viewModel.cellBrushSize

        val tileX: Int = x shr DEFAULT_TILE_SIZE.log2
        val tileY: Int = y shr DEFAULT_TILE_SIZE.log2
        val bounds = spatialGridBoundsManager.get(tileX, tileY)
        if (bounds == null) {
            Log.e(TAG, "No spatial grid found at x=$x, y=$y.")
            return
        }

        val normX = x - (bounds.minX shl DEFAULT_TILE_SIZE.log2)
        val normY = y - (bounds.minY shl DEFAULT_TILE_SIZE.log2)

        spatialGridManager.putCells(
            id = bounds.id,
            centerX = normX,
            centerY = normY,
            cellStateId = cellStateId,
            radius = radius
        )
    }

    private suspend fun applySpatialGridInputBufferAt(x: Int, y: Int) {
        val tileX: Int = x shr DEFAULT_TILE_SIZE.log2
        val tileY: Int = y shr DEFAULT_TILE_SIZE.log2

        spatialGridBoundsManager.get(tileX, tileY)?.let { bounds ->
            spatialGridManager.applyInputBuffer(bounds.id)
        }
    }


    private val scaleGestureDetector by lazy {
        ScaleGestureDetector(
            requireContext(),
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    val scale = detector.scaleFactor
                    lifecycle.coroutineScope.launch {
                        renderThread.get().zoom(scale)
                    }
                    return true
                }
            }
        )
    }

    private val gestureDetector by lazy {
        GestureDetector(
            requireContext(),
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dX: Float, dY: Float): Boolean {
                    lifecycle.coroutineScope.launch {
                        renderThread.get().move(dX, dY)
                    }
                    return true
                }

                override fun onLongPress(e: MotionEvent) {
                    openSimulationControlOrCreateSimulationDialog(e.x, e.y)
                }
            }
        )
    }

    override fun onTouch(view: View?, event: MotionEvent?): Boolean {
        if (event == null) return false
        val screenX = event.x
        val screenY = event.y

        when (event.actionMasked) {
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL,
            MotionEvent.ACTION_POINTER_UP -> {
                viewModel.selectedSpatialGridId = null
                lifecycle.coroutineScope.launch {
                    val (x, y) = renderThread.get().screenToWorld(screenX, screenY)
                    applySpatialGridInputBufferAt(x.toInt(), y.toInt())
                }
                return true
            }
        }

        when (viewModel.fieldMode) {
            FieldMode.MOVE -> {
                viewModel.selectedSpatialGridId?.let {
                    move(it, screenX, screenY)
                }
                scaleGestureDetector.onTouchEvent(event)
                gestureDetector.onTouchEvent(event)
            }

            FieldMode.DRAW -> {
                putCells(screenX, screenY)
            }

            else -> {
            }
        }

        return true
    }

    private fun move(id: Long, screenX: Float, screenY: Float) {
        lifecycle.coroutineScope.launch {
            val (x, y) = renderThread.get().screenToWorld(screenX, screenY)
            moveSpatialGrid(id, x.toInt(), y.toInt())
        }
    }

    private fun openSimulationControlOrCreateSimulationDialog(screenX: Float, screenY: Float) {
        lifecycle.coroutineScope.launch {
            val (x, y) = renderThread.get().screenToWorld(screenX, screenY)
            val spatialGrid = getSpatialGridAt(x.toInt(), y.toInt())

            if (spatialGrid != null) {
                //viewModel.selectedSpatialGridId = spatialGrid.id

                val spId = spatialGrid.id
                if (isRuleComputing(spId)) {
                    stopRuleComputing(spId)
                } else {
                    startRuleComputing(spId)
                }

               /*
                val simId = bounds.id
                viewModel.updateCellStateCount(simId)

                */

            }

            /*
            if (simulation != null) {
                openSimulationControlDialog(x, y)
            } else {
                openCreateNewSimulationDialog(x, y)
            }
             */
        }
    }

    private fun openSimulationControlDialog(worldX: Int, worldY: Int) {
        SimulationControlDialogFragment.newInstance(
            worldX, worldY
        ).show(parentFragmentManager, TAG)
    }

    private fun openCreateNewSimulationDialog(worldX: Int, worldY: Int) {
        CreateNewSimulationDialogFragment.newInstance(
            worldX, worldY
        ).show(parentFragmentManager, TAG)
    }

    private fun putCells(screenX: Float, screenY: Float) {
        lifecycle.coroutineScope.launch {
            if (renderThread.get().getZoom() > 1f) {
                Log.i(TAG, "Drawing is not possible at a scale larger than 1:1.")
                return@launch
            }

            val (worldX, worldY) = renderThread.get().screenToWorld(screenX, screenY)
            putCells(worldX.toInt(), worldY.toInt())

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

        val simulationFactory: suspend (Int, Int, Int, Int, InitialContent, Rule) -> (Long) = { x, y, w, h, initialContent, rule ->
            val id = viewModel.createSimulation(rule)
            createSpatialGrid(id, x, y, w, h, initialContent)
            val spatialGridInstance = spatialGridManager.get(id)!!
            spatialGridInstance.cellStateColorTable.fillWithRandomColors()
            spatialGridInstance.cellStateColorTable.edit(1u, Color.WHITE)
            id
        }

        val id1 = simulationFactory(0, 0, 1000, 1000, InitialContent.RANDOM, rule)
        val simulation = viewModel.getSimulation(id1)!!
        simulation.statisticsBroadcast.subscribe { genNumber, currGenDur, avgGenDur ->
            Log.i(
                TAG,
                "Gen number: ${genNumber}, " +
                        "Curr gen duration: $currGenDur ms, " +
                        "Avg gen duration: $avgGenDur ms."
            )
        }

        /*
        val id2 = simulationFactory(0, 0, 2046, 2046, InitialContent.RANDOM, rule)
        val id3 = simulationFactory(200, 200, 2046, 2046, InitialContent.RANDOM, rule)
        val id4 = simulationFactory(200, 200, 2046, 2046, InitialContent.RANDOM, rule)
        val id5 = simulationFactory(200, 200, 2046, 2046, InitialContent.RANDOM, rule)
        val id7 = simulationFactory(200, 200, 2046, 2046, InitialContent.RANDOM, rule)
        val id8 = simulationFactory(200, 200, 2046, 2046, InitialContent.RANDOM, rule)

         */



        /*
        val id2 = simulationFactory(0, 0, 128, 128, InitialContent.RANDOM, rule)
        val id3 = simulationFactory(200, 200, 128, 128, InitialContent.RANDOM, rule)
        val id4 = simulationFactory(-200, -200, 128, 128, InitialContent.RANDOM, rule)
        val id5 = simulationFactory(200, -200, 128 * 2, 128 * 2, InitialContent.RANDOM, rule)
        val id6 = simulationFactory(400, 400, 128, 128, InitialContent.RANDOM, rule)
        val id7 = simulationFactory(1, 0, 128, 128, InitialContent.RANDOM, rule)
        val id8 = simulationFactory(1500, 1500, 1000, 1000, InitialContent.RANDOM, rule)
        val id9 = simulationFactory(1500, 1500, 1000, 1000, InitialContent.RANDOM, rule)
        val id10 = simulationFactory(1500, 1500, 1128, 1128, InitialContent.RANDOM, rule)
        val id11 = simulationFactory(1500, 1500, 128 * 2, 128 * 2, InitialContent.RANDOM, rule)
        val id12 = simulationFactory(-1500, 1500, 700, 700, InitialContent.RANDOM, rule)
        val id13 = simulationFactory(-1128, 1128, 1128, 1128, InitialContent.RANDOM, rule)
        val id14 = simulationFactory(5, 0, 1128, 1128, InitialContent.RANDOM, rule)
        val id15 = simulationFactory(-1128, 0, 1128, 1128, InitialContent.RANDOM, rule)
        val id16 = simulationFactory(1, 1, 128 * 2, 128 * 2, InitialContent.RANDOM, rule)
        val id17 = simulationFactory(0, 0, 128, 128, InitialContent.RANDOM, rule)

         */



    }

}



