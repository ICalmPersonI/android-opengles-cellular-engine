package com.calmperson.cellular_field_fragment.simulation_context_panel

import android.content.Context
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.core.transition.addListener
import androidx.core.view.marginTop
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior

class SimulationContextPanel @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {
    private val binding = SimulationContextPanelBinding.inflate(LayoutInflater.from(context), this)

    val simpleStatisticsPane = binding.simpleStatisticsPane
    val detailStatisticsPane = binding.detailStatisticsPane
    val infoPane = binding.infoPane
    val simulationActionBar = binding.simulationActionBar
    val drawModePane = binding.drawModePane

    init {
        post {
            val behavior = BottomSheetBehavior.from(this)
            behavior.peekHeight = binding.peekPane.height + binding.peekPane.marginTop
        }
    }

    fun show() {
        val behavior = BottomSheetBehavior.from(this)
        behavior.isHideable = false
        behavior.state = BottomSheetBehavior.STATE_COLLAPSED
    }

    fun hide() {
        val behavior = BottomSheetBehavior.from(this)
        behavior.isHideable = true
        behavior.state = BottomSheetBehavior.STATE_HIDDEN
    }

    fun showDrawModePanel() {
        val transition = AutoTransition().apply {
            addListener(
                onEnd = {
                    TransitionManager.beginDelayedTransition(binding.peekPane)
                    val behavior = BottomSheetBehavior.from(this@SimulationContextPanel)
                    behavior.peekHeight = binding.peekPane.height + binding.peekPane.marginTop
                }
            )
        }
        TransitionManager.beginDelayedTransition(binding.peekPane, transition)
        binding.drawModePane.visibility = VISIBLE
    }

    fun hideDrawModePanel() {
        val transition = AutoTransition().apply {
            addListener(
                onEnd = {
                    TransitionManager.beginDelayedTransition(binding.peekPane)
                    val behavior = BottomSheetBehavior.from(this@SimulationContextPanel)
                    behavior.peekHeight = binding.peekPane.height + binding.peekPane.marginTop
                }
            )
        }
        TransitionManager.beginDelayedTransition(binding.peekPane, transition)
        binding.drawModePane.visibility = GONE
    }

}