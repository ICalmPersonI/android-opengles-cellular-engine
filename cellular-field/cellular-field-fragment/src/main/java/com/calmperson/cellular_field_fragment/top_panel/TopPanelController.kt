package com.calmperson.cellular_field_fragment.top_panel

import android.view.View
import androidx.constraintlayout.widget.ConstraintSet
import androidx.lifecycle.Lifecycle
import androidx.transition.TransitionManager
import com.calmperson.cellular_field_fragment.CellularFieldController
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.databinding.TopPanelBinding

class TopPanelController(
    private val binding: TopPanelBinding,
    private val cellularFieldFragmentViewModel: CellularFieldFragmentViewModel,
    private val cellularFieldController: CellularFieldController,
    private val cellularFieldFragmentLifecycle: Lifecycle
) {

    val isPanelOpen: Boolean
        get() = _isPanelOpen
    val isDetailStatisticsPaneOpen: Boolean
        get() = _isDetailStatisticsPaneOpen
    val isDrawModeSlidersPaneOpen: Boolean
        get() = _isDrawModeSlidersPaneOpen

    val simulationControlPane = SimulationControlPane(binding.simulationControlPane)
    val drawModeSlidersPane = DrawModeSlidersPane(binding.drawModeSlidersPane)
    val simpleStatisticsPane = SimpleStatisticsPane(binding.simpleStatisticsPane)
    val detailStatisticPane = DetailStatisticPane(binding.detailsStatisticsPane)

    private var _isPanelOpen = true
    private var _isDetailStatisticsPaneOpen = true
    private var _isDrawModeSlidersPaneOpen = true

    fun setup() {
        simulationControlPane.setupSimulationProcessorFrequencySlider(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel,
            cellularFieldController = cellularFieldController,
            cellularFieldFragmentLifecycle = cellularFieldFragmentLifecycle
        )
        simulationControlPane.setupPlayPauseButton(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel,
            cellularFieldController = cellularFieldController,
            cellularFieldFragmentLifecycle = cellularFieldFragmentLifecycle
        )
        simulationControlPane.setupEnableDrawModeButton(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel
        )
        simulationControlPane.setupShowDetailStatisticsPaneButton(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel
        )
        simulationControlPane.setupSaveButton()


        drawModeSlidersPane.setupCellBrushSize(cellularFieldFragmentViewModel)
        drawModeSlidersPane.setupCellBrushStateId(cellularFieldFragmentViewModel)

        detailStatisticPane.setup(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel,
            cellularFieldController = cellularFieldController,
            cellularFieldFragmentLifecycle = cellularFieldFragmentLifecycle
        )
        detailStatisticPane.setupBarChart()
        detailStatisticPane.configBarChart()
    }

    fun openPanel() {
        if (_isPanelOpen) return
        val panel = binding.root
        panel.post {
            panel.animate().translationYBy(panel.height.toFloat())
                .setDuration(300)
                .withStartAction { panel.visibility = View.VISIBLE }
                .start()
        }
        _isPanelOpen = true
    }

    fun closePanel() {
        if (!_isPanelOpen) return
        val panel = binding.root
        panel.post {
            panel.animate().translationY(-panel.height.toFloat())
                .setDuration(300)
                .withEndAction { panel.visibility = View.GONE }
                .start()
        }
        _isPanelOpen = false
    }

    fun openDetailStatisticsPane() {
        if (_isDetailStatisticsPaneOpen) return
        openPane(binding.detailsStatisticsPane.root)
        _isDetailStatisticsPaneOpen = true
    }

    fun closeDetailStatisticsPane() {
        if (!_isDetailStatisticsPaneOpen) return
        closePane(binding.detailsStatisticsPane.root)
        _isDetailStatisticsPaneOpen = false
    }

    fun openDrawModeSlidersPane() {
        if (_isDrawModeSlidersPaneOpen) return
        openPane(binding.drawModeSlidersPane.root)
        _isDrawModeSlidersPaneOpen = true
    }

    fun closeDrawModeSlidersPane() {
        if (!_isDrawModeSlidersPaneOpen) return
        closePane(binding.drawModeSlidersPane.root)
        _isDrawModeSlidersPaneOpen = false
    }

    private fun openPane(pane: View) {
        val root = binding.root
        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(pane.id, View.VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)
    }

    private fun closePane(pane: View) {
        val root = binding.root
        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(pane.id, View.GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)
    }
}