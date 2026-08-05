package com.calmperson.cellular_field_fragment.simulation_context_panel

import android.content.Context
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.core.view.marginBottom
import androidx.core.view.marginTop
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.findViewTreeViewModelStoreOwner
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelBinding
import com.calmperson.cellular_field_fragment.simulation_context_panel.action_pane.SimulationActionPane
import com.calmperson.cellular_field_fragment.simulation_context_panel.draw_mode_pane.DrawModePaneViewModel
import com.calmperson.cellular_field_fragment.simulation_context_panel.simulation_frequency_pane.SimulationFrequencyPaneViewModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class SimulationContextPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        addTransition(ChangeBounds())
        ordering = TransitionSet.ORDERING_TOGETHER
        duration = 300L
    }

    private val binding = SimulationContextPanelBinding.inflate(LayoutInflater.from(context), this)

    val simpleStatisticsPane = binding.simpleStatisticsPane
    val simulationInspectorPane = binding.simulationInspectorPane
    val infoPane = binding.infoPane
    val simulationActionPane = binding.simulationActionPane
    val drawModePane = binding.drawModePane
    val simulationFrequencyPane = binding.simulationFrequencyPane
    val editPane = binding.editPane

    init {
        visibility = INVISIBLE
        orientation = VERTICAL

        binding.dragHandle.isClickable = false
        binding.dragHandle.isFocusable = true

        drawModePane.cellBrushStateValueContainer.setOnClickListener {
            if (drawModePane.isCellStatePickerOpen) {
                drawModePane.hideCellStatePicker(this)
            } else {
                drawModePane.showCellStatePicker(this)
            }
        }

    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()

        fun View.totalHeight(): Int = height + marginTop + marginBottom

        val behavior = BottomSheetBehavior.from(this)
        behavior.isFitToContents = false
        behavior.isDraggable = true

        behavior.state = BottomSheetBehavior.STATE_HIDDEN

        this.visibility = VISIBLE

        binding.halfExpandedPane.addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
            val peekHeight = binding.peekPane.totalHeight() + binding.dragHandle.height
            val peekDividerHeight = binding.dividerPeekPane.totalHeight()

            val parent = binding.root.parent as? View ?: return@addOnLayoutChangeListener
            val parentHeight = parent.height.toFloat()

            if (parentHeight == 0f) return@addOnLayoutChangeListener

            behavior.peekHeight = peekHeight

            val visibleHeight = peekHeight + peekDividerHeight + view.totalHeight()
            val ratio = visibleHeight / parentHeight

            when {
                ratio < 0.1f -> behavior.state = BottomSheetBehavior.STATE_HIDDEN
                ratio > 0.9f -> behavior.state = BottomSheetBehavior.STATE_EXPANDED
                else -> behavior.halfExpandedRatio = ratio
            }
        }


        val lifecycleOwner = findViewTreeLifecycleOwner() ?: throw IllegalStateException()
        val viewModelStoreOwner = findViewTreeViewModelStoreOwner() ?: throw IllegalStateException()

        val drawModePaneViewModel = ViewModelProvider(viewModelStoreOwner)[DrawModePaneViewModel::class.java]
        drawModePaneViewModel.isDrawModeEnabled
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isEnabled ->
                if (isEnabled) {
                    simulationActionPane.setDrawModeToggleButtonState(SimulationActionPane.DrawingModeToggleButtonState.Enable)
                    showDrawModePane()
                } else {
                    simulationActionPane.setDrawModeToggleButtonState(SimulationActionPane.DrawingModeToggleButtonState.Disable)
                    hideDrawModePane()
                }
            }.launchIn(lifecycleOwner.lifecycleScope)

        val simulationFrequencyPaneViewModel = ViewModelProvider(viewModelStoreOwner)[SimulationFrequencyPaneViewModel::class.java]
        simulationFrequencyPaneViewModel.isPaneOpen
            .flowWithLifecycle(lifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { isOpen ->
                if (isOpen) {
                    simulationActionPane.setSimulationFrequencyPaneState(SimulationActionPane.SimulationFrequencyPaneToggleButtonState.Open)
                    showSimulationFrequencyPane()
                } else {
                    simulationActionPane.setSimulationFrequencyPaneState(SimulationActionPane.SimulationFrequencyPaneToggleButtonState.Close)
                    hideSimulationFrequencyPane()
                }
            }.launchIn(lifecycleOwner.lifecycleScope)
    }

    fun setSimulationName(name: String) {
        binding.simulationName.text = name
    }

    fun show() {
        val behavior = BottomSheetBehavior.from(this)
        behavior.state = BottomSheetBehavior.STATE_COLLAPSED
        behavior.isHideable = false
    }

    fun hide() {
        val behavior = BottomSheetBehavior.from(this)
        behavior.isHideable = true
        behavior.state = BottomSheetBehavior.STATE_HIDDEN
    }

    fun isHidden(): Boolean {
        val behavior = BottomSheetBehavior.from(this)
        return behavior.state == BottomSheetBehavior.STATE_HIDDEN
    }

    fun isVisible(): Boolean {
        val behavior = BottomSheetBehavior.from(this)
        return behavior.state != BottomSheetBehavior.STATE_HIDDEN
    }

    fun resetScrollView() {
        binding.scrollView.fullScroll(FOCUS_UP)
    }

    private fun showDrawModePane() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.drawModePane.visibility = VISIBLE
    }

    private fun hideDrawModePane() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.drawModePane.visibility = GONE
    }

    private fun showSimulationFrequencyPane() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.simulationFrequencyPane.visibility = VISIBLE
    }

    private fun hideSimulationFrequencyPane() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.simulationFrequencyPane.visibility = GONE
    }

}