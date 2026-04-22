package com.calmperson.cellular_field_fragment.simulation_context_panel

import android.content.Context
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.core.view.marginBottom
import androidx.core.view.marginTop
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior

class SimulationContextPanel @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        addTransition(ChangeBounds())
        ordering = TransitionSet.ORDERING_TOGETHER
        duration = 600L
    }

    private val binding = SimulationContextPanelBinding.inflate(LayoutInflater.from(context), this)

    val simpleStatisticsPane = binding.simpleStatisticsPane
    val detailStatisticsPane = binding.detailStatisticsPane
    val infoPane = binding.infoPane
    val simulationActionPane = binding.simulationActionPane
    val drawModePane = binding.drawModePane

    val editPane = binding.editPane

    init {
        isClickable = true
        isFocusable = true

        post {
            val behavior = BottomSheetBehavior.from(this)
            behavior.isFitToContents = false

            val peekPaneFullHeight = binding.peekPane.height + binding.peekPane.marginTop + binding.peekPane.marginBottom
            behavior.peekHeight = peekPaneFullHeight

            val peekAndHalfExpandedPanesDividerFullHeight = binding.peekAndHalfExpandedPanesDivider.height + binding.peekAndHalfExpandedPanesDivider.marginTop + binding.peekAndHalfExpandedPanesDivider.marginBottom

            binding.halfExpandedPane.addOnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
                val expectedHeight = peekPaneFullHeight + peekAndHalfExpandedPanesDividerFullHeight + view.height

                val parent = binding.root.parent as? View
                val totalHeight = parent?.height?.toFloat() ?: 0f

                val ratio = (expectedHeight / totalHeight).coerceIn(0.1f..0.9f)
                behavior.halfExpandedRatio = ratio
            }
        }

        drawModePane.cellBrushStateValueContainer.setOnClickListener {
            if (drawModePane.isCellStatePickerOpen) {
                drawModePane.hideCellStatePicker(this)
            } else {
                drawModePane.showCellStatePicker(this)
            }
        }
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

    fun showDrawModePane() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.drawModePane.visibility = VISIBLE
    }

    fun hideDrawModePane() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.drawModePane.visibility = GONE
    }

}