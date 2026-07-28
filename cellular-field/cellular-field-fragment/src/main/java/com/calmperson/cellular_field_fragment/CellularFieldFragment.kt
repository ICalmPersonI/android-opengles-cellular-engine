package com.calmperson.cellular_field_fragment

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.transition.Fade
import androidx.transition.TransitionSet
import android.util.Log
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.SurfaceHolder
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.transition.TransitionManager
import com.calmperson.cellular_field_fragment.cellular_field_context_panel.simulation_list_page.SimulationListPageRecyclerViewItem
import com.calmperson.cellular_field_fragment.dialog_fragment.edit_create_simulation.EditCreateSimulationDialogFragment
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import com.calmperson.cellular_field_fragment.CellularFieldGlSessionModule.Companion.DEFAULT_TILE_SIZE
import com.calmperson.cellular_field_fragment.simulation_context_panel.action_pane.SimulationActionPane
import com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane.bar_chart.SimulationInspectorPaneBarChartData
import com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane.SimulationInspectorPaneViewModel
import com.calmperson.gl.session.api.GlSession
import com.calmperson.resources.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.ExperimentalUuidApi


@AndroidEntryPoint
class CellularFieldFragment : Fragment(), SurfaceHolder.Callback, View.OnTouchListener {

    companion object {
        val TAG = CellularFieldFragment::class.simpleName!!
    }

    private val dataSyncTransitionSet = TransitionSet().apply {
        addTransition(Fade())
        duration = 250L
    }

    @Inject
    lateinit var glSession: GlSession

    @Inject
    lateinit var cellularFieldGlSessionModule: CellularFieldGlSessionModule

    private val viewModel: CellularFieldFragmentViewModel by viewModels()
    private val simulationInspectorPaneViewModel: SimulationInspectorPaneViewModel by viewModels()

    private var _binding: CellularFieldFragmentBinding? = null
    private val binding: CellularFieldFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    @SuppressLint("ClickableViewAccessibility")
    @OptIn(ExperimentalCoroutinesApi::class)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = CellularFieldFragmentBinding.inflate(inflater, container, false)
        binding.surfaceViewContainer.setOnTouchListener(this)
        binding.surfaceView.holder.addCallback(this)

        setupSimulationInspectorPane()
        setupSimulationActionPane()
        setupDrawModePane()
        setupSimulationEditPane()
        setupSimulationList()
        setupCellularFieldSettingsPage()

        syncSimulationContextPanelVisibility()
        syncSimulationListPage()
        syncSimulationList()
        syncSimulationContextPanel()

        observeIsDrawModeEnabled()
        observeSelectedSimulationStatistics()
        observeCellularFieldFrequencyScale()
        observeIsSimulationFramesEnabled()
        observeIsGridEnabled()
        observeIsDebugInformationEnabled()

        return binding.root
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        glSession.detachSurface()
        glSession.attachSurface(holder.surface)
        cellularFieldGlSessionModule.cellularFieldRenderer.start()
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun surfaceDestroyed(holder: SurfaceHolder) {
        runBlocking {
            cellularFieldGlSessionModule.cellularFieldRenderer.stop()
        }
        glSession.detachSurface()
        holder.surface.release()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        runBlocking {
            cellularFieldGlSessionModule.cellularFieldRenderer.stop()
        }
        glSession.attachSurface(holder.surface)
        runBlocking {
            cellularFieldGlSessionModule.cellularFieldRenderer.resize(width, height)
            cellularFieldGlSessionModule.cellularFieldRenderer.start()
        }
    }

    private fun syncSimulationList() {
        viewModel.simulationList
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { list ->
                TransitionManager.beginDelayedTransition(
                    binding.root,
                    dataSyncTransitionSet
                )
                binding.loadingBackground.visibility = View.VISIBLE
                binding.loadingProgressIndicator.visibility = View.VISIBLE

                cellularFieldGlSessionModule.simulationRuntimeController.sync(list)

                TransitionManager.beginDelayedTransition(
                    binding.root,
                    dataSyncTransitionSet
                )
                binding.loadingBackground.visibility = View.GONE
                binding.loadingProgressIndicator.visibility = View.GONE
            }
            .onEach { list ->
                val id = viewModel.selectedSimulation.value?.id ?: return@onEach
                if (list.none { it.id == id }) {
                    viewModel.selectSimulation(null)
                }
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    @OptIn(ExperimentalUuidApi::class)
    private fun syncSimulationContextPanel() {
        viewModel.selectedSimulation
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .filterNotNull().onEach { simulation ->
                val controller = cellularFieldGlSessionModule.simulationRuntimeController
                val contextPanel = binding.simulationContextPanel

                if (!controller.isExist(simulation.id)) {
                    viewModel.selectSimulation(null)
                    Log.e(
                        TAG,
                        "Previously existing simulation with id ${simulation.id} was not found."
                    )
                    return@onEach
                }

                val isActive = controller.isActive(simulation.id)
                val colors = controller.getCellStateColorTable(simulation.id)

                withContext(Dispatchers.Main) {
                    contextPanel.setSimulationName(simulation.name)
                    val ruleName = viewModel.getRuleName(simulation.ruleId)
                    contextPanel.infoPane.update(
                        id = simulation.id.toString(),
                        name = simulation.name,
                        width = simulation.width.toString(),
                        height = simulation.height.toString(),
                        ruleName = ruleName.toString()
                    )
                    contextPanel.simulationActionPane.setPlayState(
                        state = if (isActive) SimulationActionPane.PlayState.Stop else SimulationActionPane.PlayState.Play
                    )
                    contextPanel.drawModePane.cellStatePicker.update(colors)
                }

                viewModel.drawModeCellStatePickerValue.value = Pair(0, colors.get(0u))
            }.launchIn(viewLifecycleOwner.lifecycleScope)


    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun observeSelectedSimulationStatistics() {
        viewModel.selectedSimulation
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .filterNotNull().flatMapLatest { simulation ->
                viewModel.getStatistics(simulation.id)
            }.filterNotNull().flatMapLatest { statistics ->
                statistics.flow.sample(100.milliseconds)
            }.onEach(
                binding.simulationContextPanel.simpleStatisticsPane::updateSimpleStatistics
            ).launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeCellularFieldFrequencyScale() {
        viewModel.cellularFieldFrequencyScaleFactor
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { scaleFactor ->
                glSession.scaleOffRenderProcessorFrequency(scaleFactor)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun syncSimulationContextPanelVisibility() {
        viewModel.selectedSimulation
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { simulation ->
                val contextPanel = binding.simulationContextPanel
                if (simulation == null) {
                    if (contextPanel.isHidden()) return@onEach
                    contextPanel.hide()
                } else {
                    if (contextPanel.isVisible()) return@onEach
                    contextPanel.show()
                }
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun syncSimulationListPage() {
        viewModel.simulationList
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .map { list ->
                list.map { simulation ->
                    SimulationListPageRecyclerViewItem(
                        simulationId = simulation.id,
                        title = simulation.name,
                        content = "${simulation.width} x ${simulation.height}"
                    )
                }
            }.onEach { list ->
                binding.cellularFieldContextPanel.simulationListPage.submitList(list)
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeIsDrawModeEnabled() {
        viewModel.isDrawModeEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isEnabled ->
                val contextPanel = binding.simulationContextPanel
                if (isEnabled) {
                    contextPanel.simulationActionPane.setDrawState(SimulationActionPane.DrawState.Enable)
                    contextPanel.showDrawModePane()
                } else {
                    contextPanel.simulationActionPane.setDrawState(SimulationActionPane.DrawState.Disable)
                    contextPanel.hideDrawModePane()
                }
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeIsSimulationFramesEnabled() {
        viewModel.isSimulationFramesEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(cellularFieldGlSessionModule.cellularFieldRenderer::enableSpatialGridFrames)
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeIsGridEnabled() {
        viewModel.isGridEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(cellularFieldGlSessionModule.cellularFieldRenderer::enableGrid)
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeIsDebugInformationEnabled() {
        viewModel.isDebugInformationEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(cellularFieldGlSessionModule.cellularFieldRenderer::enableDebugInformation)
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun setupSimulationInspectorPane() {
        val pane = binding.simulationContextPanel.simulationInspectorPane
        pane.setOnRefreshChartButton {
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                val simId = viewModel.selectedSimulation.value?.id ?: return@launch
                updateInspectorPaneChart(simId)
            }
        }
    }

    private fun setupDrawModePane() {
        val pane = binding.simulationContextPanel.drawModePane
        pane.cellBrushSizeSlider.bindCellBrushSize(viewModel.drawModeCellBrushSize)
        pane.bindCellBrushValue(viewModel.drawModeCellStatePickerValue)
        pane.cellStatePicker.setOnItemClickListener { cellState, _ ->
            val simController = cellularFieldGlSessionModule.simulationRuntimeController
            val simId = viewModel.selectedSimulation.value?.id ?: return@setOnItemClickListener
            val colors = simController.getCellStateColorTable(simId).getColors()
            val color = colors[cellState]
            viewModel.drawModeCellStatePickerValue.value = Pair(cellState, color.argb())
        }
    }

    private fun setupSimulationActionPane() {
        val pane = binding.simulationContextPanel.simulationActionPane

        pane.setOnPlayStopButtonClickListener {
            val simId = viewModel.selectedSimulation.value?.id ?: return@setOnPlayStopButtonClickListener
            val controller = cellularFieldGlSessionModule.simulationRuntimeController

            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                val isActive = controller.isActive(simId)
                if (isActive) {
                    controller.stop(simId)
                    pane.setPlayState(SimulationActionPane.PlayState.Play)
                } else {
                    controller.start(simId, DEFAULT_TILE_SIZE)
                    pane.setPlayState(SimulationActionPane.PlayState.Stop)
                }
            }
        }

        pane.setOnDrawModeButtonClickListener {
            if (viewModel.isDrawModeEnabled.value) {
                viewModel.disableDrawMode()
            } else {
                viewModel.enableDrawMode()
            }
        }

        pane.setOnStepForwardButtonClickListener {
            val simId = viewModel.selectedSimulation.value?.id ?: return@setOnStepForwardButtonClickListener
            val controller = cellularFieldGlSessionModule.simulationRuntimeController
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                controller.stepForward(simId, DEFAULT_TILE_SIZE)
            }
        }

    }

    private fun setupSimulationEditPane() {
        val pane = binding.simulationContextPanel.editPane

        pane.setOnResetSimulationButtonClickListener {
            val simulation = viewModel.selectedSimulation.value ?: return@setOnResetSimulationButtonClickListener
            openResetSimulationDialog(simulation.id, simulation.name)
        }

        pane.setOnDeleteButtonClickListener {
            val simulation = viewModel.selectedSimulation.value ?: return@setOnDeleteButtonClickListener
            openDeleteSimulationDialog(
                simulationId = simulation.id,
                simulationName = simulation.name
            )
        }

        pane.setOnSaveSimulationButtonClickListener {
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                val id = viewModel.selectedSimulation.value?.id ?: return@launch

                pane.lockSaveButton()

                val controller = cellularFieldGlSessionModule.simulationRuntimeController
                controller.saveState(id)

                val context = requireContext()
                val text = context.resources.getText(R.string.simulation_state_has_been_saved)
                Toast.makeText(context, text, Toast.LENGTH_SHORT).show()

                pane.unlockSaveButton()
            }
        }

        pane.setOnEditButtonClickListener {
            val id = viewModel.selectedSimulation.value?.id ?: return@setOnEditButtonClickListener
            openEditSimulationDialogFragment(id)
        }
    }

    private fun setupSimulationList() {
        val page = binding.cellularFieldContextPanel.simulationListPage
        page.setOnItemClickListener { simulationId ->
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                val controller = cellularFieldGlSessionModule.simulationRuntimeController
                val bounds = controller.getBounds(simulationId)
                val x = DEFAULT_TILE_SIZE.sizeInUnits(bounds.centerX)
                val y = DEFAULT_TILE_SIZE.sizeInUnits(bounds.centerY)
                cellularFieldGlSessionModule.cellularFieldRenderer.moveTo(x, y)
                viewModel.selectSimulation(simulationId)
            }
        }
    }

    private fun setupCellularFieldSettingsPage() {
        val page = binding.cellularFieldContextPanel.settingsPage
        page.bindCellularFieldProcessorFrequencyStateFlow(viewModel.cellularFieldFrequencyScaleFactor)
        page.bindShowFramesSwitch(viewModel.isSimulationFramesEnabled)
        page.bindShowGridSwitch(viewModel.isGridEnabled)
        page.bindShowDebugInfoSwitch(viewModel.isDebugInformationEnabled)
    }

    private fun updateInspectorPaneChart(simId: Long) {
        val controller = cellularFieldGlSessionModule.simulationRuntimeController

        val def = viewLifecycleOwner.lifecycle.coroutineScope.async {
            val colors = controller.getCellStateColorTable(simId).getColors()
            val result = controller.requestSimulationFieldStats(simId)
            result.map { stateStats ->
                SimulationInspectorPaneBarChartData(
                    state = stateStats.state,
                    value = stateStats.count,
                    percentage = stateStats.percentage,
                    color = colors[stateStats.state.toInt()].argb()
                )
            }
        }

        binding.simulationContextPanel.simulationInspectorPane.isDataUpdating(true)

        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            val result = def.await()
            simulationInspectorPaneViewModel.updateData(result)
            binding.simulationContextPanel.simulationInspectorPane.isDataUpdating(false)
        }
    }

    private var draggedSimulationId: Long? = null

    private val scaleGestureDetector by lazy {
        ScaleGestureDetector(
            requireContext(),
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    val scale = detector.scaleFactor
                    viewLifecycleOwner.lifecycle.coroutineScope.launch {
                        cellularFieldGlSessionModule.cellularFieldRenderer.zoom(scale)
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

                override fun onScroll(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    dX: Float,
                    dY: Float
                ): Boolean {
                    if (viewModel.isDrawModeEnabled.value) return false
                    viewLifecycleOwner.lifecycle.coroutineScope.launch {
                        cellularFieldGlSessionModule.cellularFieldRenderer.move(dX, -dY)
                    }
                    return true
                }

                override fun onDown(e: MotionEvent): Boolean {
                    return true
                }

                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    viewLifecycleOwner.lifecycle.coroutineScope.launch {
                        val (x, y) = cellularFieldGlSessionModule.cellularFieldRenderer.screenToWorld(
                            e.x,
                            e.y
                        )
                        val simId = cellularFieldGlSessionModule.simulationRuntimeController.getAt(
                            x.toInt(),
                            y.toInt()
                        )?.id ?: run {
                            openCreateSimulationDialogFragment(x.toInt(), y.toInt())
                            return@launch
                        }
                        if (viewModel.selectedSimulation.value == null || viewModel.selectedSimulation.value!!.id != simId) {
                            viewModel.selectSimulation(simId)
                        } else {
                            viewModel.selectSimulation(null)
                        }
                    }
                    return true
                }

                override fun onLongPress(e: MotionEvent) {
                    viewLifecycleOwner.lifecycle.coroutineScope.launch {
                        val (x, y) = cellularFieldGlSessionModule.cellularFieldRenderer.screenToWorld(
                            e.x,
                            e.y
                        )
                        val simId = cellularFieldGlSessionModule.simulationRuntimeController.getAt(
                            x.toInt(),
                            y.toInt()
                        )?.id ?: return@launch
                        draggedSimulationId = simId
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

        val session = cellularFieldGlSessionModule

        suspend fun applyBuffer() {
            val simId = viewModel.selectedSimulation.value?.id ?: return
            session.simulationRuntimeController.applyInputBuffer(simId)
        }

        suspend fun move(id: Long, screenX: Float, screenY: Float) {
            val (x, y) = session.cellularFieldRenderer.screenToWorld(screenX, screenY)
            session.simulationRuntimeController.move(id, x.toInt(), y.toInt())
        }

        suspend fun putCells(screenX: Float, screenY: Float) {
            if (session.cellularFieldRenderer.getZoom() > 1f) {
                Log.i(TAG, "Drawing is not possible at a scale larger than 1:1.")
                return
            }

            val (x, y) = session.cellularFieldRenderer.screenToWorld(screenX, screenY)
            session.simulationRuntimeController.putCells(
                x = x.toInt(),
                y = y.toInt(),
                cellStateId = viewModel.drawModeCellStatePickerValue.value.first.toUByte(),
                radius = viewModel.drawModeCellBrushSize.value.toInt()
            )
        }

        if (viewModel.isDrawModeEnabled.value) {
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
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
        when (event.actionMasked) {
            MotionEvent.ACTION_UP,
            MotionEvent.ACTION_CANCEL,
            MotionEvent.ACTION_POINTER_UP -> {
                draggedSimulationId?.let { id ->
                    viewLifecycleOwner.lifecycle.coroutineScope.launch {
                        session.simulationRuntimeController.saveState(id)
                    }
                }
                draggedSimulationId = null
            }
        }
        draggedSimulationId?.let { id ->
            viewLifecycleOwner.lifecycle.coroutineScope.launch { move(id, screenX, screenY) }
        }

        scaleGestureDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        return true
    }


    private fun openCreateSimulationDialogFragment(touchX: Int, touchY: Int) {
        val dialog = EditCreateSimulationDialogFragment()
        dialog.arguments = Bundle().apply {
            putInt(EditCreateSimulationDialogFragment.Args.TOUCH_X, touchX)
            putInt(EditCreateSimulationDialogFragment.Args.TOUCH_Y, touchY)
        }
        dialog.show(childFragmentManager, EditCreateSimulationDialogFragment.TAG)
    }

    private fun openEditSimulationDialogFragment(simulationId: Long) {
        val dialog = EditCreateSimulationDialogFragment()
        dialog.arguments = Bundle().apply {
            putLong(EditCreateSimulationDialogFragment.Args.SIMULATION_ID, simulationId)
            putBoolean(EditCreateSimulationDialogFragment.Args.RUN_AS_EDIT_SIMULATION, true)
        }
        dialog.show(childFragmentManager, EditCreateSimulationDialogFragment.TAG)
    }

    private fun openResetSimulationDialog(simulationId: Long, simulationName: String) {
        val controller = cellularFieldGlSessionModule.simulationRuntimeController

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.reset_simulation_dialog_title)
            .setMessage(
                resources.getString(
                    R.string.reset_simulation_dialog_content,
                    simulationName
                )
            )
            .setNeutralButton(R.string.cancel) { _, _ -> }
            .setNegativeButton(R.string.discard) { _, _ -> }
            .setPositiveButton(R.string.reset) { _, _ ->
                viewLifecycleOwner.lifecycle.coroutineScope.launch {
                    controller.reset(simulationId)
                }
            }.show()
    }

    private fun openDeleteSimulationDialog(simulationId: Long, simulationName: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_simulation_dialog_title)
            .setMessage(resources.getString(
                    R.string.delete_simulation_dialog_content,
                    simulationName
                ))
            .setNeutralButton(R.string.cancel) { _, _ -> }
            .setNegativeButton(R.string.discard) { _, _ -> }
            .setPositiveButton(R.string.reset) { _, _ ->
                viewLifecycleOwner.lifecycle.coroutineScope.launch {
                    viewModel.deleteSimulation(simulationId)
                }
            }.show()
    }

}



