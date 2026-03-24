package com.calmperson.cellular_field_fragment

import android.annotation.SuppressLint
import android.graphics.Color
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.action_panel.ActionPanelController
import com.calmperson.cellular_field_fragment.simulation_context_panel.control_panel.ControlPanelController
import com.calmperson.cellular_field_fragment.simulation_context_panel.panels_controller.SimulationContextPanelPanelsMediator
import com.calmperson.cellular_field_fragment.simulation_context_panel.panels_controller.SimulationContextPanelPanelsController
import com.calmperson.cellular_field_fragment.simulation_context_panel.statistics_panel.StatisticsPanelController
import com.calmperson.factory.api.CellularEngineFactory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds


@AndroidEntryPoint
class CellularFieldFragment : Fragment(), SurfaceHolder.Callback, View.OnTouchListener {

    companion object {
        private val TAG = CellularFieldFragment::class.simpleName
    }

    @Inject
    lateinit var cellularEngineFactory: CellularEngineFactory

    private val viewModel: CellularFieldFragmentViewModel by viewModels()
    private val simulationContextPanelPanelsController: SimulationContextPanelPanelsController by viewModels()

    private val controller: CellularFieldController by lazy {
        CellularFieldController(viewModel, cellularEngineFactory)
    }

    private lateinit var binding: CellularFieldFragmentBinding
    private lateinit var simulationContextPanelPanelsMediator: SimulationContextPanelPanelsMediator
    private lateinit var controlPanelController: ControlPanelController
    private lateinit var actionPanelController: ActionPanelController
    private lateinit var statisticsPanelController: StatisticsPanelController

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = CellularFieldFragmentBinding.inflate(inflater, container, false)
        binding.surfaceView.holder?.addCallback(this)

        simulationContextPanelPanelsMediator = SimulationContextPanelPanelsMediator(
            binding = binding,
            fragment = this,
            cellularFieldFragmentViewModel = viewModel,
        )

        controlPanelController = ControlPanelController(
            binding = binding.controlPanel,
            simulationContextPanelPanelsController = simulationContextPanelPanelsController
        )
        actionPanelController = ActionPanelController(
            binding = binding.actionPanel,
            fragmentViewModel = viewModel,
            simulationContextPanelPanelsController = simulationContextPanelPanelsController,
            cellularFieldController = controller
        )
        statisticsPanelController = StatisticsPanelController(
            binding = binding.statisticsPanel,
            viewModel = viewModel,
            controller = controller
        )

        binding.actionPanel.drawModePanel.cellBrushSize = viewModel.cellBrushSize

        observeCellBrushSize()

        return binding.root
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun surfaceCreated(holder: SurfaceHolder) {
        controller.onSurfaceCreated(holder)
        binding.surfaceView.setOnTouchListener(this)
        observeSelectedSimulation()
        observeSelectedStateId()
    }

    override fun surfaceDestroyed(p0: SurfaceHolder) {
        controller.onSurfaceDestroyed()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        controller.onSurfaceChanged(width, height)
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private fun observeSelectedSimulation() {
        controller.coroutineScope?.launch {
            viewModel.selectedSimulation.filterNotNull().onEach { simulation ->
                val spatialGridInstance = controller.getSpatialGrid(simulation.id) ?: return@onEach
                val isActive = controller.simulationRuntimeController?.isActive(simulation.id) ?: false
                val cellStateId = viewModel.selectedCellStateId.value.toUByte()
                val color = spatialGridInstance.cellStateColorTable.getColor(cellStateId)
                withContext(Dispatchers.Main) {
                    binding.simulationNamePanel.setSimulationName(simulation.toString())
                    actionPanelController.updatePlayPauseIcon(play = !isActive)
                    val androidColor = Color.valueOf(color.r, color.g, color.b, color.a).toArgb()
                    actionPanelController.setSelectedStateId(cellStateId.toInt(), androidColor)
                }
            }.filterNotNull().flatMapLatest { simulation ->
                simulation.statisticsBroadcast.flow.sample(100.milliseconds)
            }.onEach(statisticsPanelController::updateSimpleStatistics).launchIn(this)
        }
    }

    private fun observeSelectedStateId() {
        controller.coroutineScope?.launch {
            viewModel.selectedCellStateId.onEach { cellStateId ->
                val simulation = viewModel.selectedSimulation.value ?: return@onEach
                val spatialGridInstance = controller.getSpatialGrid(simulation.id) ?: return@onEach
                val color = spatialGridInstance.cellStateColorTable.getColor(cellStateId.toUByte())
                val androidColor = Color.valueOf(color.r, color.g, color.b, color.a).toArgb()
                actionPanelController.setSelectedStateId(cellStateId.toInt(), androidColor)
            }.launchIn(this)
        }
    }

    private fun observeCellBrushSize() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.cellBrushSize.onEach { value ->
                    val min = binding.actionPanel.drawModePanel.cellBrushSizeSlider.valueFrom - 1
                    val max = binding.actionPanel.drawModePanel.cellBrushSizeSlider.valueTo
                    val scaleFactor = ((value - min) / (max - min))
                    binding.actionPanel.drawModePanel.cellBrushSizeSliderView.scaleX = scaleFactor
                    binding.actionPanel.drawModePanel.cellBrushSizeSliderView.scaleY = scaleFactor
                }.launchIn(this)
            }
        }
    }

    private var draggedSimulationId: Long? = null

    private val scaleGestureDetector by lazy {
        ScaleGestureDetector(
            requireContext(),
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    val scale = detector.scaleFactor
                    lifecycle.coroutineScope.launch {
                        controller.scaleCameraZoom(scale)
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
                    if (viewModel.isDrawModeEnabled.value) return false
                    controller.coroutineScope?.launch {
                        controller.moveCamera(dX, -dY)
                    }
                    return true
                }

                override fun onDown(e: MotionEvent): Boolean {
                    return true
                }

                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    controller.coroutineScope?.launch {
                        val (x, y) = controller.screenToWorld(e.x, e.y) ?: return@launch
                        val sp = controller.getSpatialGridAt(x.toInt(), y.toInt()) ?: return@launch
                        if (viewModel.selectedSimulation.value == null || viewModel.selectedSimulation.value!!.id != sp.id) {
                            viewModel.selectSimulation(sp.id)
                            viewModel.selectSpatialGrid(sp)
                        } else {
                            viewModel.selectSimulation(null)
                            viewModel.selectSpatialGrid(null)
                        }
                    }
                    return true
                }

                override fun onLongPress(e: MotionEvent) {
                    controller.coroutineScope?.launch {
                        val (x, y) = controller.screenToWorld(e.x, e.y) ?: return@launch
                        val spId =
                            controller.getSpatialGridAt(x.toInt(), y.toInt())?.id ?: return@launch
                        draggedSimulationId = spId
                    }
                }
            }
        )
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View?, event: MotionEvent?): Boolean {
        if (event == null) return false

        val screenX = event.x
        val screenY = event.y

        suspend fun applyBuffer() {
            val simulationId = viewModel.selectedSimulation.value?.id ?: return
            controller.applyInputBuffer(simulationId)
        }

        suspend fun move(id: Long, screenX: Float, screenY: Float) {
            controller.screenToWorld(screenX, screenY)?.let { (x, y) ->
                controller.moveSpatialGrid(id, x.toInt(), y.toInt())
            }
        }

        suspend fun putCells(screenX: Float, screenY: Float) {
            if ((controller.getCameraZoom() ?: 0f) > 1f) {
                Log.i(TAG, "Drawing is not possible at a scale larger than 1:1.")
                return
            }

            controller.screenToWorld(screenX, screenY)?.let { (x, y) ->
                controller.putCells(x.toInt(), y.toInt())
            }
        }

        if (viewModel.isDrawModeEnabled.value) {
            controller.coroutineScope?.launch {
                when (event.actionMasked) {
                    MotionEvent.ACTION_UP,
                    MotionEvent.ACTION_CANCEL,
                    MotionEvent.ACTION_POINTER_UP -> applyBuffer()
                    else -> putCells(screenX, screenY)
                }
            }
            return true
        }

        // Drag mode
        controller.coroutineScope?.launch {
            when (event.actionMasked) {
                MotionEvent.ACTION_UP,
                MotionEvent.ACTION_CANCEL,
                MotionEvent.ACTION_POINTER_UP -> {
                    draggedSimulationId = null
                }
            }
            draggedSimulationId?.let { move(it, screenX, screenY) }
        }

        scaleGestureDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        return true
    }

}



