package com.calmperson.cellular_field_fragment.cellular_field_context_panel

import android.content.Context
import android.graphics.Color
import android.transition.TransitionManager
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelBinding
import com.google.android.material.transition.platform.MaterialArcMotion
import com.google.android.material.transition.platform.MaterialContainerTransform
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.core.view.isVisible

class CellularFieldContextPanel @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val binding = CellularFieldContextPanelBinding.inflate(LayoutInflater.from(context), this)

    init {
        collapsePanel()

        binding.revealPanelFab.setOnClickListener {
            revealPanel()
        }

        binding.collapsePanelButton.setOnClickListener {
            collapsePanel()
        }

        binding.showCellularFieldFrequencySliderPaneButton.setOnClickListener {
            if (binding.cellularFieldNavigationPane.isVisible) {
                hidePane(binding.cellularFieldNavigationPane)
            }
            showPane(binding.cellularFieldFrequencySliderPane)
        }

        binding.showNavigationPaneButton.setOnClickListener {
            if (binding.cellularFieldFrequencySliderPane.isVisible) {
                hidePane(binding.cellularFieldFrequencySliderPane)
            }
            showPane(binding.cellularFieldNavigationPane)
        }
    }

    fun setStateFlow(flow: MutableStateFlow<Int>) {
        binding.cellularFieldFrequencySliderPane.setStateFlow(flow)
    }

    private fun revealPanel() {
        val transform = MaterialContainerTransform().apply {
            startView = binding.revealPanelFab
            endView = binding.content

            addTarget(endView)

            duration = 600L
            pathMotion = MaterialArcMotion()

            scrimColor = Color.TRANSPARENT
            transitionDirection = MaterialContainerTransform.TRANSITION_DIRECTION_ENTER
            fitMode = MaterialContainerTransform.FIT_MODE_HEIGHT
            fadeMode = MaterialContainerTransform.FADE_MODE_IN
            //fadeProgressThresholds = MaterialContainerTransform.ProgressThresholds(0.0f, 1f)
        }

        TransitionManager.beginDelayedTransition(this, transform)
        binding.revealPanelFab.visibility = GONE
        binding.content.visibility = VISIBLE
    }

    private fun collapsePanel() {
        val transform = MaterialContainerTransform().apply {
            startView =  binding.content
            endView = binding.revealPanelFab

            addTarget(endView)

            duration = 600L
            pathMotion = MaterialArcMotion()

            scrimColor = Color.TRANSPARENT
            transitionDirection = MaterialContainerTransform.TRANSITION_DIRECTION_RETURN
            fitMode = MaterialContainerTransform.FIT_MODE_HEIGHT
            fadeMode = MaterialContainerTransform.FADE_MODE_OUT
            //fadeProgressThresholds = MaterialContainerTransform.ProgressThresholds(0.0f, 1f)
        }

        TransitionManager.beginDelayedTransition(this, transform)
        binding.revealPanelFab.visibility = VISIBLE
        binding.content.visibility = GONE
    }

    private fun showPane(pane: View) {
        val root = this
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(pane.id, VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)
        pane.visibility = VISIBLE
    }

    private fun hidePane(pane: View) {
        val root = this
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(pane.id, GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)
        pane.visibility = GONE
    }

}