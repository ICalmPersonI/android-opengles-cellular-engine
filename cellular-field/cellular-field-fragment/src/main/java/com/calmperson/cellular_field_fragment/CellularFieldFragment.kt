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
import com.calmperson.api.gl.color.Color
import com.calmperson.cellular_field_fragment.cellular_field_context_panel.simulation_list_page.SimulationListPageRecyclerViewItem
import com.calmperson.cellular_field_fragment.edit_create_simulation_dialog_framgnet.EditCreateSimulationDialogFragment
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import com.calmperson.cellular_field_fragment.edit_create_simulation_dialog_framgnet.EditCreateSimulationDialogFragmentViewModel
import com.calmperson.factory.api.CellularEngineFactory
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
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
    private val editCreateSimulationDialogFragmentViewModel: EditCreateSimulationDialogFragmentViewModel by viewModels()

    private val controller: CellularFieldController by lazy {
        CellularFieldController(viewModel, cellularEngineFactory)
    }

    private lateinit var binding: CellularFieldFragmentBinding

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = CellularFieldFragmentBinding.inflate(inflater, container, false)
        binding.surfaceView.holder?.addCallback(this)

        setupSimulationContextPanel()
        setupSimulationActionPane()
        setupDrawModePanel()

        setupSimulationList()

        observeCreateSimulationEvent()
        observeOpenEditCreateSimulationDialog()

        observeIsDrawModeEnabled()

        observeSimulationList()

        binding.cellularFieldContextPanel.settingsPage.bindCellularFieldProcessorFrequencyStateFlow(viewModel.cellularFieldFrequencyScale)

        return binding.root
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun surfaceCreated(holder: SurfaceHolder) {
        controller.onSurfaceCreated(holder)
        binding.surfaceView.setOnTouchListener(this)
        observeSelectedSimulation()
        observeCellularFieldFrequencyScale()
    }

    override fun surfaceDestroyed(p0: SurfaceHolder) {
        controller.onSurfaceDestroyed()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        controller.onSurfaceChanged(width, height)
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    private fun observeSelectedSimulation() {
        binding.root.post {
            controller.coroutineScope?.launch {
                viewModel.selectedSimulation.onEach { simulation ->
                    if (simulation == null) {
                        binding.simulationContextPanel.hide()
                    } else {
                        binding.simulationContextPanel.show()
                    }
                }.filterNotNull().onEach { simulation ->
                    val isActive = controller.simulationRuntimeController?.isActive(simulation.id) ?: false
                    val grid = controller.getSpatialGrid(simulation.id) ?: return@onEach
                    val colors = grid.cellStateColorTable.getColors().map { color ->
                        android.graphics.Color.valueOf(color.toArgb())
                    }
                    withContext(Dispatchers.Main) {
                        binding.simulationContextPanel.setSimulationName(simulation.name)
                        binding.simulationContextPanel.simulationActionPane.updatePlayPauseIcon(play = !isActive)
                        binding.simulationContextPanel.drawModePane.cellStatePicker.setColors(colors)
                        viewModel.drawModeCellStatePickerValue.value = Pair(1, colors[1].toArgb())
                    }
                }.flatMapLatest { simulation ->
                    simulation.statisticsBroadcast.flow.sample(100.milliseconds)
                }.onEach(binding.simulationContextPanel.simpleStatisticsPane::updateSimpleStatistics).catch {
                    Log.e(TAG, "", it)
                }.launchIn(this)
            }
        }
    }

    private fun observeCreateSimulationEvent() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                editCreateSimulationDialogFragmentViewModel.createSimulationEventMutableSharedFlow.onEach { event ->
                    val (x, y) = event.position
                    controller.coroutineScope?.coroutineContext?.let {
                        withContext(it) {
                            val id = viewModel.createSimulation(event.name, event.width, event.height, event.rule)
                            controller.createSpatialGrid(id, x, y, event.width, event.height, event.fieldInitialContent)
                            val spatialGridInstance = controller.getSpatialGrid(id)!!
                            spatialGridInstance.cellStateColorTable.fillWith(
                                start = Color.rgba8888ToColor(0x00afb9ff.toInt()),
                                end = Color.rgba8888ToColor(0x03045eff.toInt())
                            )
                            spatialGridInstance.cellStateColorTable.edit(1u, Color.WHITE)
                        }
                    }
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }
    }

    private fun observeOpenEditCreateSimulationDialog() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            editCreateSimulationDialogFragmentViewModel.openEditCreateSimulationDialogEventSharedFlow.filterNotNull().onEach { event ->
                val dialog = EditCreateSimulationDialogFragment()
                dialog.show(childFragmentManager, EditCreateSimulationDialogFragment::class.simpleName)
            }.catch { Log.e(TAG, "", it) }.launchIn(this)
        }
    }

    private fun observeCellularFieldFrequencyScale() {
        controller.coroutineScope?.launch {
            viewModel.cellularFieldFrequencyScale.onEach { scaleFactor ->
                controller.scaleOffRenderProcessorFrequency(scaleFactor)
            }.catch { Log.e(TAG, "", it) }.launchIn(this)
        }
    }

    private fun observeIsDrawModeEnabled() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.isDrawModeEnabled.onEach { isEnabled ->
                    binding.simulationContextPanel.simulationActionPane.setOnDrawModeButtonChecked(isEnabled)
                    if (isEnabled) {
                        binding.simulationContextPanel.showDrawModePane()
                    } else {
                        binding.simulationContextPanel.hideDrawModePane()
                    }
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }
    }

    private fun observeSimulationList() {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.simulationList.map { list ->
                    list.map { simulation ->
                        SimulationListPageRecyclerViewItem(
                            simulationId = simulation.id,
                            title = simulation.name,
                            content = "${simulation.width} x ${simulation.height}"
                        )
                    }
                }.onEach { list ->
                    binding.cellularFieldContextPanel.simulationListPage.submitList(list)
                }.catch { Log.e(TAG, "", it) }.launchIn(this)
            }
        }
    }

    private fun setupDrawModePanel() = with(binding.simulationContextPanel.drawModePane) {
        cellBrushSizeSlider.bindCellBrushSizeStateFlow(viewModel.drawModeCellBrushSize)
        bindCellBrushValueFlowStateFlow(viewModel.drawModeCellStatePickerValue)
        setOnCellStatePickerItemClickListener { cellState ->
            val simId = viewModel.selectedSimulation.value?.id ?: return@setOnCellStatePickerItemClickListener
            val colors = controller.getSpatialGrid(simId)?.cellStateColorTable?.getColors() ?: return@setOnCellStatePickerItemClickListener
            val color = colors[cellState.toInt()]
            viewModel.drawModeCellStatePickerValue.value = Pair(cellState.toInt(), color.toArgb())
        }
    }

    private fun setupSimulationContextPanel() = with(binding.simulationContextPanel) {
        detailStatisticsPane.setOnRefreshChartButton {
            controller.coroutineScope?.launch {
                viewModel.selectedSimulation.value?.id?.let { id ->
                    val count = IntArray(256)
                    controller.requestByteBuffer(id)?.forEach { cellStateId ->
                        count[cellStateId.toUByte().toInt()]++
                    }
                    val colors = controller.getSpatialGrid(id)?.cellStateColorTable?.getColors() ?: return@launch
                    val data = count.mapIndexed { index, value ->
                        val color = android.graphics.Color.valueOf(colors[index].toArgb())
                        Pair(value, color)
                    }
                    withContext(Dispatchers.Main) { detailStatisticsPane.updateChartData(data) }
                }
            }
        }
    }

    private fun setupSimulationActionPane() = with(binding.simulationContextPanel.simulationActionPane) {
        setOnPausePlayButtonClickListener {
            val simId = viewModel.selectedSimulation.value?.id
            val simulationRuntimeController = controller.simulationRuntimeController
            if (simId == null || simulationRuntimeController == null) return@setOnPausePlayButtonClickListener
            controller.coroutineScope?.launch {
                val isActive = simulationRuntimeController.isActive(simId)
                if (isActive) {
                    simulationRuntimeController.stop(simId)
                    withContext(Dispatchers.Main) { updatePlayPauseIcon(play = true) }
                } else {
                    simulationRuntimeController.start(simId, CellularFieldController.DEFAULT_TILE_SIZE)
                    withContext(Dispatchers.Main) { updatePlayPauseIcon(play = false) }
                }
            }
        }

        setOnDrawModeButtonClickListener {
            if (viewModel.isDrawModeEnabled.value) {
                viewModel.disableDrawMode()
            } else {
                viewModel.enableDrawMode()
            }
        }
    }

    private fun setupSimulationList() {
        binding.cellularFieldContextPanel.simulationListPage.setOnItemClickListener { simulationId ->
            controller.coroutineScope?.launch {
                controller.getSpatialGridBounds(simulationId)?.let { bounds ->
                    controller.moveCameraTo(bounds.centerX, bounds.centerY)
                }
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
                        val sp = controller.getSpatialGridAt(x.toInt(), y.toInt()) ?: run {
                            editCreateSimulationDialogFragmentViewModel.openDialog(x.toInt(), y.toInt())
                            return@launch
                        }
                        if (viewModel.selectedSimulation.value == null || viewModel.selectedSimulation.value!!.id != sp.id) {
                            viewModel.selectSimulation(sp.id)
                        } else {
                            viewModel.selectSimulation(null)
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



