package com.calmperson.cellular_field_fragment.celluar_field_context_panel

import android.transition.TransitionManager
import android.view.View
import androidx.constraintlayout.widget.ConstraintSet
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.cellular_field_fragment.CellularFieldController
import com.calmperson.cellular_field_fragment.CellularFieldFragment
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.ViewStateViewModel
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelBinding
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class CellularFieldContextPanelController(
    private val fragment: CellularFieldFragment,
    private val binding: CellularFieldContextPanelBinding,
    private val cellularFieldController: CellularFieldController,
    private val fragmentViewModel: CellularFieldFragmentViewModel,
    private val viewStateViewModel: ViewStateViewModel,
) {

    init {

        binding.drawModePanel.cellBrushSize = viewStateViewModel.cellBrushSize

        observeCellBrushSize()
        observeIsDrawModeEnabled()
        observeIsSettingsPanelOpen()
    }


    private fun observeCellBrushSize() = with(fragment) {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewStateViewModel.cellBrushSize.onEach { value ->
                    val min = binding.drawModePanel.cellBrushSizeSlider.valueFrom - 1
                    val max = binding.drawModePanel.cellBrushSizeSlider.valueTo
                    val scaleFactor = ((value - min) / (max - min))
                    binding.drawModePanel.cellBrushSizeSliderView.scaleX = scaleFactor
                    binding.drawModePanel.cellBrushSizeSliderView.scaleY = scaleFactor
                }.launchIn(this)
            }
        }
    }

    private fun observeIsDrawModeEnabled() = with(fragment) {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                fragmentViewModel.isDrawModeEnabled.onEach { isEnabled ->
                    if (isEnabled) {
                        openDrawModePanel()
                    } else {
                        closeDrawModePanel()
                    }
                }.launchIn(this)
            }
        }
    }

    private fun observeIsSettingsPanelOpen() = with(fragment) {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewStateViewModel.isSettingsPanelOpen.onEach { isOpen ->
                    if (isOpen) {
                        openSettingsPanel()
                    } else {
                        closeSettingsPanel()
                    }
                }.launchIn(this)
            }
        }
    }

    private fun openDrawModePanel() {
        val root = binding.root
        val panel = binding.drawModePanel.root
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, View.VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = View.VISIBLE
        }
    }

    private fun closeDrawModePanel() {
        val root = binding.root
        val panel = binding.drawModePanel.root
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, View.GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = View.GONE
        }
    }

    private fun openSettingsPanel() {
        val root = binding.root
        val panel = binding.settingsPanel.root
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, View.VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = View.VISIBLE
        }
    }

    private fun closeSettingsPanel() {
        val root = binding.root
        val panel = binding.settingsPanel.root
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, View.GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = View.GONE
        }
    }

}