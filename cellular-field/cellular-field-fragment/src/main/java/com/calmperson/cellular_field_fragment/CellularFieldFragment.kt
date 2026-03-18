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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import com.calmperson.cellular_field_fragment.top_panel.TopPanelController
import com.calmperson.factory.api.CellularEngineFactory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class CellularFieldFragment : Fragment(), SurfaceHolder.Callback, View.OnTouchListener {

    companion object {
        private val TAG = CellularFieldFragment::class.simpleName
    }

    @Inject
    lateinit var cellularEngineFactory: CellularEngineFactory

    private val viewModel: CellularFieldFragmentViewModel by viewModels()

    private val controller: CellularFieldController by lazy {
        CellularFieldController(viewModel, cellularEngineFactory)
    }

    private lateinit var binding: CellularFieldFragmentBinding
    private lateinit var topPanelController: TopPanelController

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = CellularFieldFragmentBinding.inflate(inflater, container, false)
        binding.surfaceView.holder?.addCallback(this)

        topPanelController = TopPanelController(
            binding = binding.topPanel,
            cellularFieldFragmentViewModel = viewModel,
            cellularFieldController = controller,
            cellularFieldFragmentLifecycle = lifecycle
        )
        topPanelController.setup()

        observeSelectedSimulation()
        observeIsEnabledDrawMode()
        observeIsDetailStatisticsPaneOpen()

        return binding.root
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun surfaceCreated(holder: SurfaceHolder) {
        controller.onSurfaceCreated(holder)
        binding.surfaceView.setOnTouchListener(this)
    }

    override fun surfaceDestroyed(p0: SurfaceHolder) {
        controller.onSurfaceDestroyed()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        controller.onSurfaceChanged(width, height)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeSelectedSimulation() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.selectedSimulation.onEach { simulation ->
                    if (simulation == null) {
                        topPanelController.closePanel()
                    } else {
                        topPanelController.simulationControlPane.setSimulationName(simulation.toString())
                        topPanelController.openPanel()

                        val isActive = controller.simulationRuntimeController?.isActive(simulation.id) ?: false
                        topPanelController.simulationControlPane.updatePlayPauseIcon(play = !isActive)
                    }
                }.filterNotNull().flatMapLatest { simulation ->
                    simulation.statisticsBroadcast.flow
                }.onEach(topPanelController.simpleStatisticsPane::update).launchIn(this)
            }
        }
    }

    private fun observeIsEnabledDrawMode() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.isDrawModeEnabled.onEach { isEnabled ->
                    if (isEnabled) {
                        topPanelController.openDrawModeSlidersPane()
                    } else {
                        topPanelController.closeDrawModeSlidersPane()
                    }
                }.launchIn(this)
            }
        }
    }

    private fun observeIsDetailStatisticsPaneOpen() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.isDetailStatisticPaneOpen.onEach { isOpen ->
                    if (isOpen) {
                        topPanelController.openDetailStatisticsPane()
                    } else {
                        topPanelController.closeDetailStatisticsPane()
                    }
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
                    lifecycle.coroutineScope.launch {
                        controller.moveCamera(dX, -dY)
                    }
                    return true
                }

                override fun onDown(e: MotionEvent): Boolean {
                    return true
                }

                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    lifecycle.coroutineScope.launch {
                        val (x, y) = controller.screenToWorld(e.x, e.y) ?: return@launch
                        val spId =
                            controller.getSpatialGridAt(x.toInt(), y.toInt())?.id ?: return@launch
                        if (viewModel.selectedSimulation.value == null || viewModel.selectedSimulation.value!!.id != spId) {
                            viewModel.selectSimulation(spId)
                        } else {
                            viewModel.selectSimulation(null)
                        }
                    }
                    return true
                }

                override fun onLongPress(e: MotionEvent) {
                    lifecycle.coroutineScope.launch {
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
            lifecycle.coroutineScope.launch {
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
        lifecycle.coroutineScope.launch {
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



