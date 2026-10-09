package com.calmperson.cellular_field_fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.SurfaceHolder
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_engine.rule.api.RuleStructPacker.packStruct
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel.Mode
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import com.calmperson.cellular_field_fragment.draw_mode_panel.DrawModePanelViewModel
import com.calmperson.cellular_field_fragment.draw_mode_panel.cell_state_struct.CellStateStructItemState
import com.calmperson.cellular_field_fragment.interaction_mode_panel.InteractionModePanel
import com.calmperson.cellular_field_fragment.interaction_mode_panel.InteractionModePanelViewModel
import com.calmperson.cellular_field_fragment.rule_list.RuleListRecyclerViewAdapter
import com.calmperson.gl.session.api.GlSession
import com.google.android.material.search.SearchView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.sample
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlin.uuid.ExperimentalUuidApi


@AndroidEntryPoint
@OptIn(ExperimentalUuidApi::class)
class CellularFieldFragment : Fragment(), SurfaceHolder.Callback, View.OnTouchListener {

    companion object {
        val TAG = CellularFieldFragment::class.simpleName!!
    }

    @Inject
    lateinit var glSession: GlSession

    @Inject
    lateinit var cellularFieldGlSessionModule: CellularFieldGlSessionModule

    private val viewModel: CellularFieldFragmentViewModel by viewModels()
    private val interactionModePanelViewModel: InteractionModePanelViewModel by viewModels()
    private val drawModePanelViewModel: DrawModePanelViewModel by viewModels()

    private var _binding: CellularFieldFragmentBinding? = null
    private val binding: CellularFieldFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = CellularFieldFragmentBinding.inflate(inflater, container, false)

        setupRuleSelector()
        setupSurfaceView()
        setupModeSelectorToolbar()
        setupInteractionModeActionPane()
        setupDrawModePanel()

        observeSimulationSimpleStatistics()
        observeIsGridEnabled()
        observeIsDebugInformationEnabled()
        observeMode()
        observeSimulationFrequency()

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

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    private fun observeSimulationSimpleStatistics() {
        val simpleStaticPane = binding.interactionModePanel.simpleStatisticsPane
        val controller = cellularFieldGlSessionModule.simulationRuntimeController
        controller.statistics
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .sample(100.milliseconds)
            .onEach(simpleStaticPane::updateSimpleStatistics)
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeIsGridEnabled() {
        viewModel.isGridEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(cellularFieldGlSessionModule.cellularFieldRenderer::enableCameraGrid)
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeIsDebugInformationEnabled() {
        viewModel.isDebugInfoEnabled
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(cellularFieldGlSessionModule.cellularFieldRenderer::enableDebugInformation)
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeMode() {
        viewModel.mode
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(::applyMode).launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeSimulationFrequency() {
        interactionModePanelViewModel.simulationFrequency
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(glSession::scaleOffRenderScopeMainLoopDelay)
            .launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun applyMode(mode: Mode) = when (mode) {
        Mode.Interaction -> {
            binding.drawModeButton.isChecked = false
            binding.interactionModeButton.isChecked = true
            binding.viewModeButton.isChecked = false

            binding.appBarLayout.visibility = View.VISIBLE

            binding.drawModePanel.visibility = View.INVISIBLE
            binding.drawModePanel.hide()

            binding.interactionModePanel.visibility = View.VISIBLE
            binding.interactionModePanel.show()
        }

        Mode.Draw -> {
            binding.drawModeButton.isChecked = true
            binding.interactionModeButton.isChecked = false
            binding.viewModeButton.isChecked = false

            binding.appBarLayout.visibility = View.VISIBLE

            binding.interactionModePanel.visibility = View.INVISIBLE
            binding.interactionModePanel.hide()

            binding.drawModePanel.visibility = View.VISIBLE
            binding.drawModePanel.show()

            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                val renderer = cellularFieldGlSessionModule.cellularFieldRenderer
                val currZoom = renderer.getZoom()
                if (currZoom > 1f) {
                    renderer.setZoom(1f)
                }
            }
        }

        Mode.View -> {
            binding.drawModeButton.isChecked = false
            binding.interactionModeButton.isChecked = false
            binding.viewModeButton.isChecked = true

            binding.interactionModePanel.visibility = View.INVISIBLE
            binding.drawModePanel.hide()

            binding.drawModePanel.visibility = View.INVISIBLE
            binding.interactionModePanel.hide()
        }
    }

    private fun setupRuleSelector() {
        val adapter = RuleListRecyclerViewAdapter { ruleId ->
            viewModel.selectRule(ruleId)
            binding.ruleListSearchView.hide()
        }
        viewModel.ruleList
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach(adapter::submitList)
            .launchIn(viewLifecycleOwner.lifecycleScope)
        binding.ruleListRecyclerView.adapter = adapter
        binding.ruleListRecyclerView.isNestedScrollingEnabled = false

        viewModel.selectedRule
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .filterNotNull()
            .onEach { rule ->
                binding.searchBar.setText(rule.name)
                drawModePanelViewModel.updateCellStateStruct(rule.stateStruct)
            }
            .launchIn(viewLifecycleOwner.lifecycleScope)

        binding.ruleListSearchView.editText.doOnTextChanged { text, _, _, _ ->
            val filtered = viewModel.ruleList.value.filter { it.ruleName.startsWith(text.toString()) }
            adapter.submitList(filtered)
        }

        binding.ruleListSearchView.addTransitionListener { _, _, newState ->
            when (newState) {
                SearchView.TransitionState.HIDING -> {}
                SearchView.TransitionState.HIDDEN -> {
                    binding.interactionModePanel.unlockDrag()
                    binding.drawModePanel.unlockDrag()
                }
                SearchView.TransitionState.SHOWING -> {}
                SearchView.TransitionState.SHOWN -> {
                    binding.interactionModePanel.lockDrag()
                    binding.drawModePanel.lockDrag()
                }
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupSurfaceView() {
        binding.surfaceView.setOnTouchListener(this)
        binding.surfaceView.holder.addCallback(this)
    }

    private fun setupModeSelectorToolbar() {
        binding.interactionModeButton.setOnClickListener {
            viewModel.setMode(Mode.Interaction)
            binding.interactionModeButton.isChecked = viewModel.mode.value is Mode.Interaction
        }

        binding.drawModeButton.setOnClickListener {
            viewModel.setMode(Mode.Draw)
            binding.drawModeButton.isChecked = viewModel.mode.value is Mode.Draw
        }

        binding.viewModeButton.setOnClickListener {
            viewModel.setMode(Mode.View)
            binding.viewModeButton.isChecked = viewModel.mode.value is Mode.View
        }
    }

    private fun setupInteractionModeActionPane() {
        val pane = binding.interactionModePanel

        val controller = cellularFieldGlSessionModule.simulationRuntimeController
        controller.isSimulationActive.flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isActive ->
                if (isActive) {
                    pane.updatePlayStopToggleButtonState(InteractionModePanel.PlayStopToggleButtonState.Stop)
                } else {
                    pane.updatePlayStopToggleButtonState(InteractionModePanel.PlayStopToggleButtonState.Play)
                }
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        pane.setOnPlayStopToggleButtonClickListener {
            val isActive = controller.isSimulationActive.value
            if (isActive) {
                viewLifecycleOwner.lifecycle.coroutineScope.launch { controller.stop() }
            } else {
                val rule = viewModel.selectedRule.value ?: return@setOnPlayStopToggleButtonClickListener
                viewLifecycleOwner.lifecycle.coroutineScope.launch { controller.start(rule.id) }
            }
        }

        pane.setOnStepForwardButtonClickListener {
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                val rule = viewModel.selectedRule.value ?: return@launch
                controller.stepForward(rule.id)
            }
        }

        pane.setOnResetButtonClickListener {
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                val rule = viewModel.selectedRule.value ?: return@launch
                controller.reset(rule.id)
            }
        }

        pane.setOnSaveButtonClickListener {
            viewLifecycleOwner.lifecycle.coroutineScope.launch {
                controller.saveState()
                showToast(
                    text = resources.getString(com.calmperson.resources.R.string.simulation_state_has_been_saved),
                    duration = Toast.LENGTH_SHORT
                )
            }
        }

    }

    private fun setupDrawModePanel() {
        binding.drawModePanel.setOnUndoButtonClickListener {

        }

        binding.drawModePanel.setOnRedoButtonClickListener {

        }
    }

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

                override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dX: Float, dY: Float): Boolean {
                    if (viewModel.mode.value is Mode.Draw) return false
                    viewLifecycleOwner.lifecycle.coroutineScope.launch {
                        cellularFieldGlSessionModule.cellularFieldRenderer.moveCamera(dX, -dY)
                    }
                    return true
                }

            }
        )
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouch(view: View?, event: MotionEvent?): Boolean {
        if (event == null) return false

        val screenX = event.x
        val screenY = event.y

        val controller = cellularFieldGlSessionModule.simulationRuntimeController
        val renderer = cellularFieldGlSessionModule.cellularFieldRenderer

        suspend fun applyBuffer() {
            controller.applyInputBuffer()
        }

        suspend fun putCells(screenX: Float, screenY: Float) {
            val rule = viewModel.selectedRule.value ?: throw IllegalStateException()
            val structValues = drawModePanelViewModel.cellStateStruct.value.map(CellStateStructItemState::value)
            val (x, y) = renderer.screenToWorld(screenX, screenY)
            val radius = drawModePanelViewModel.cellBrushSizeSliderValue.value
            controller.putCells(
                x = x.toInt(),
                y = y.toInt(),
                cellState = rule.packStruct(structValues),
                radius = radius.toInt()
            )

        }

        if (viewModel.mode.value is Mode.Draw) {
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



