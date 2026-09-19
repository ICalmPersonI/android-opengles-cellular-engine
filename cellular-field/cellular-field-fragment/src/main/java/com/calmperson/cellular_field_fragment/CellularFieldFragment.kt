package com.calmperson.cellular_field_fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.transition.Fade
import android.transition.TransitionManager
import android.transition.TransitionSet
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
import com.calmperson.api.gl.color.Color
import com.calmperson.color_scheme_view.ColorSchemeViewValue
import com.calmperson.cellular_engine.rule.api.Rule
import com.calmperson.cellular_field_fragment.dialog.edit_create_simulation.EditCreateSimulationDialogFragment
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import com.calmperson.cellular_field_fragment.CellularFieldGlSessionModule.Companion.DEFAULT_TILE_SIZE
import com.calmperson.cellular_field_fragment.dialog.simulation_list.SimulationListSideSheetDialog
import com.calmperson.cellular_field_fragment.simulation_context_panel.action_pane.SimulationActionPane
import com.calmperson.cellular_field_fragment.simulation_context_panel.draw_mode_pane.DrawModePaneViewModel
import com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane.bar_chart.SimulationInspectorPaneBarChartData
import com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_inspector_pane.SimulationInspectorPaneViewModel
import com.calmperson.cellular_field_fragment.sync_overlay.SyncOverlay
import com.calmperson.gl.session.api.GlSession
import com.calmperson.resources.R
import com.calmperson.simulation.api.Simulation
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.ExperimentalUuidApi


@AndroidEntryPoint
class CellularFieldFragment : Fragment(), SurfaceHolder.Callback, View.OnTouchListener {

    companion object {
        val TAG = CellularFieldFragment::class.simpleName!!
    }

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        duration = 150L
    }

    @Inject
    lateinit var glSession: GlSession

    @Inject
    lateinit var cellularFieldGlSessionModule: CellularFieldGlSessionModule

    private val simulationInspectorPaneViewModel: SimulationInspectorPaneViewModel by viewModels()
    private val drawModePaneViewModel: DrawModePaneViewModel by viewModels()
    private val viewModel: CellularFieldFragmentViewModel by viewModels()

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

        binding.openSimulationListDialogFragmentFab.setOnClickListener {
            val dialog = SimulationListSideSheetDialog()
            dialog.show(childFragmentManager, SimulationListSideSheetDialog.TAG)
        }

        setupSimulationInspectorPane()
        setupSimulationActionPane()
        setupDrawModePane()
        setupSimulationEditPane()

        syncSimulationContextPanelVisibility()
        syncCellularField()

        observeSelectedSimulation()
        observeSelectedSimulationRule()
        observeSelectedSimulationStatistics()
        observeIsSimulationFramesEnabled()
        observeIsGridEnabled()
        observeIsDebugInformationEnabled()

        return binding.root
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        glSession.detachSurface()
        glSession.attachSurface(holder.surface)
        cellularFieldGlSessionModule.cellularFieldRenderer.start()
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        runBlocking { cellularFieldGlSessionModule.cellularFieldRenderer.stop() }
        glSession.detachSurface()
        holder.surface.release()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        runBlocking { cellularFieldGlSessionModule.cellularFieldRenderer.stop() }
        glSession.attachSurface(holder.surface)
        runBlocking {
            cellularFieldGlSessionModule.cellularFieldRenderer.resize(width, height)
            cellularFieldGlSessionModule.cellularFieldRenderer.start()
        }
    }

    private fun syncCellularField() {
        viewModel.simulationList
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { list ->
                binding.syncOverlay.setState(SyncOverlay.State.Syncing)
                cellularFieldGlSessionModule.simulationRuntimeController.sync(list)
                binding.syncOverlay.setState(SyncOverlay.State.Ready)
            }.onEach(::syncSelectedSimulation)
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private suspend fun syncSelectedSimulation(list: List<Simulation>) {
        val id = viewModel.selectedSimulation.value?.id ?: return
        val selectedSimulation = list.firstOrNull { sim -> sim.id == id }
        if (selectedSimulation == null) {
            viewModel.selectSimulation(null)
            binding.simulationContextPanel.resetScrollView()
        } else {
            updateSimulationContextPanel(selectedSimulation)
        }
    }

    private fun observeSelectedSimulation() {
        viewModel.selectedSimulation
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(::updateOpenSimulationListDialogFragmentFab)
            .filterNotNull()
            .onEach(::syncCameraWithSimulation)
            .onEach(::updateSimulationContextPanel)
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeSelectedSimulationRule() {
        viewModel.selectedSimulationRule
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .filterNotNull()
            .onEach { rule ->

                val pane = binding.simulationContextPanel.drawModePane
                val colors = when (rule) {
                    is Rule.Commited -> rule.colorScheme.getAsArgb()
                    is Rule.Draft -> emptyList()
                }
                pane.cellStatePicker.update(colors)
                drawModePaneViewModel.setCellStatePickerValue(
                    value = ColorSchemeViewValue(0, colors[0])
                )

            }
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private suspend fun syncCameraWithSimulation(simulation: Simulation) {
        val renderer = cellularFieldGlSessionModule.cellularFieldRenderer
        if (renderer.isInViewport(simulation.id)) return
        focusSimulation(simulation.id)
    }

    private suspend fun updateOpenSimulationListDialogFragmentFab(simulation: Simulation?) {
        val fabVisibility = if (simulation == null) View.VISIBLE else View.GONE
        TransitionManager.beginDelayedTransition(binding.root, transitionSet)
        binding.openSimulationListDialogFragmentFab.visibility = fabVisibility
    }

    @OptIn(ExperimentalUuidApi::class)
    private suspend fun updateSimulationContextPanel(simulation: Simulation) {
        val controller = cellularFieldGlSessionModule.simulationRuntimeController
        val contextPanel = binding.simulationContextPanel

        contextPanel.setSimulationName(simulation.name)

        contextPanel.simulationActionPane.setPlayStopToggleButtonState(
            state = if (controller.isActive(simulation.id)) {
                SimulationActionPane.PlayStopToggleButtonState.Stop
            } else {
                SimulationActionPane.PlayStopToggleButtonState.Play
            }
        )

        contextPanel.infoPane.set(
            id = simulation.id.toString(),
            name = simulation.name,
            width = simulation.width.toString(),
            height = simulation.height.toString(),
            ruleName = viewModel.getRuleName(simulation.ruleId).toString()
        )

    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun observeSelectedSimulationStatistics() {
        val simpleStaticPane = binding.simulationContextPanel.simpleStatisticsPane
        viewModel.selectedSimulation
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .filterNotNull().flatMapLatest { simulation ->
                viewModel.getStatistics(simulation.id)
            }.filterNotNull().flatMapLatest { statistics ->
                statistics.flow.sample(100.milliseconds)
            }.onEach(simpleStaticPane::updateSimpleStatistics)
            .launchIn(viewLifecycleOwner.lifecycleScope)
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
        viewModel.isDebugInfoEnabled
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
        pane.cellStatePicker.setOnItemClickListener { cellState, _ ->
            val rule = viewModel.selectedSimulationRule.value ?: return@setOnItemClickListener
            val colors = when (rule) {
                is Rule.Commited -> rule.colorScheme.getColors()
                is Rule.Draft -> emptyList()
            }
            val color = try {
                colors[cellState]
            } catch (_: IndexOutOfBoundsException) {
                Color.TRANSPARENT
            }
            drawModePaneViewModel.setCellStatePickerValue(
                value = ColorSchemeViewValue(cellState, color.argb())
            )
        }
    }

    private fun setupSimulationActionPane() {
        val pane = binding.simulationContextPanel.simulationActionPane

        pane.setOnPlayStopToggleButtonClickListener {
            val simId = viewModel.selectedSimulation.value?.id ?: return@setOnPlayStopToggleButtonClickListener
            val controller = cellularFieldGlSessionModule.simulationRuntimeController

            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                val isActive = controller.isActive(simId)
                if (isActive) {
                    controller.stop(simId)
                    pane.setPlayStopToggleButtonState(SimulationActionPane.PlayStopToggleButtonState.Play)
                } else {
                    controller.start(simId, DEFAULT_TILE_SIZE)
                    pane.setPlayStopToggleButtonState(SimulationActionPane.PlayStopToggleButtonState.Stop)
                }
            }
        }

        pane.setOnDrawModeToggleButtonClickListener {
            drawModePaneViewModel.isDrawModeEnabled(
                value = !drawModePaneViewModel.isDrawModeEnabled.value
            )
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
                val text = context.resources.getString(R.string.simulation_state_has_been_saved)
                showToast(text, Toast.LENGTH_SHORT)

                pane.unlockSaveButton()
            }
        }

        pane.setOnEditButtonClickListener {
            val id = viewModel.selectedSimulation.value?.id ?: return@setOnEditButtonClickListener
            openEditSimulationDialogFragment(id, glSession.maxAvailableTextureSize)
        }
    }

    private suspend fun focusSimulation(simulationId: Long) {
        val controller = cellularFieldGlSessionModule.simulationRuntimeController
        val bounds = controller.getBounds(simulationId)
        val x = DEFAULT_TILE_SIZE.sizeInUnits(bounds.centerX)
        val y = DEFAULT_TILE_SIZE.sizeInUnits(bounds.centerY)
        cellularFieldGlSessionModule.cellularFieldRenderer.moveTo(x, y)
    }

    private fun updateInspectorPaneChart(simId: Long) {
        val controller = cellularFieldGlSessionModule.simulationRuntimeController

        val def = viewLifecycleOwner.lifecycle.coroutineScope.async {
            val rule = viewModel.selectedSimulationRule.value ?: throw IllegalStateException()
            val colors = when (rule) {
                is Rule.Commited -> rule.colorScheme.getColors()
                is Rule.Draft -> emptyList()
            }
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

    private fun openCreateSimulationDialogFragment(touchX: Int, touchY: Int, maxTextureSize: Int) {
        val dialog = EditCreateSimulationDialogFragment()
        dialog.arguments = Bundle().apply {
            putInt(EditCreateSimulationDialogFragment.Args.TOUCH_X, touchX)
            putInt(EditCreateSimulationDialogFragment.Args.TOUCH_Y, touchY)
            putInt(EditCreateSimulationDialogFragment.Args.MAX_TEXTURE_SIZE, maxTextureSize)
        }
        dialog.show(childFragmentManager, EditCreateSimulationDialogFragment.TAG)
    }

    private fun openEditSimulationDialogFragment(simulationId: Long, maxTextureSize: Int) {
        val dialog = EditCreateSimulationDialogFragment()
        dialog.arguments = Bundle().apply {
            putLong(EditCreateSimulationDialogFragment.Args.SIMULATION_ID, simulationId)
            putBoolean(EditCreateSimulationDialogFragment.Args.RUN_AS_EDIT_SIMULATION, true)
            putInt(EditCreateSimulationDialogFragment.Args.MAX_TEXTURE_SIZE, maxTextureSize)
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
            .setPositiveButton(R.string.reset) { _, _ ->
                viewLifecycleOwner.lifecycle.coroutineScope.launch {
                    controller.reset(simulationId)
                }
            }.show()
    }

    private fun openDeleteSimulationDialog(simulationId: Long, simulationName: String) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_simulation_dialog_title)
            .setMessage(resources.getString(R.string.delete_simulation_dialog_content, simulationName))
            .setNeutralButton(R.string.cancel) { _, _ -> }
            .setPositiveButton(R.string.delete) { _, _ ->
                viewLifecycleOwner.lifecycle.coroutineScope.launch {
                    viewModel.deleteSimulation(simulationId)
                }
            }.show()
    }



    private var draggedSimulationId: Long? = null

    private val scaleGestureDetector by lazy {
        ScaleGestureDetector(
            requireContext(),
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    val scale = detector.scaleFactor
                    viewLifecycleOwner.lifecycle.coroutineScope.launch {
                        val zoom = cellularFieldGlSessionModule.cellularFieldRenderer.zoom(scale)
                        binding.statusPanel.updateScaleRatio(zoom)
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
                    if (drawModePaneViewModel.isDrawModeEnabled.value) return false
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
                            if (viewModel.selectedSimulation.value != null) {
                                viewModel.selectSimulation(null)
                                return@launch
                            }
                            openCreateSimulationDialogFragment(x.toInt(), y.toInt(), glSession.maxAvailableTextureSize)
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
                showToast(resources.getString(R.string.drawing_scale_limit), Toast.LENGTH_SHORT)
                return
            }

            val (x, y) = session.cellularFieldRenderer.screenToWorld(screenX, screenY)
            val (colorId, _) = drawModePaneViewModel.cellStatePickerValue.value
            val radius = drawModePaneViewModel.cellBrushSizeSliderValue.value
            session.simulationRuntimeController.putCells(
                x = x.toInt(),
                y = y.toInt(),
                cellStateId = colorId.toUByte(),
                radius = radius.toInt()
            )
        }

        if (drawModePaneViewModel.isDrawModeEnabled.value) {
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

    private var toast: Toast? = null

    private fun showToast(text: String, duration: Int) {
        toast?.cancel()
        toast = Toast.makeText(requireContext(), text, duration)
        toast?.show()
    }

}



