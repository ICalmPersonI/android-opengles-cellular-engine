package com.calmperson.cellular_field_fragment.simulation_context_panel

import android.view.View
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.transition.TransitionManager
import com.calmperson.cellular_field_fragment.CellularFieldController
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding

class SimulationContextPanelController(
    private val binding: CellularFieldFragmentBinding,
    private val cellularFieldFragmentViewModel: CellularFieldFragmentViewModel,
    private val cellularFieldController: CellularFieldController
) {

    val controlPanel = ControlPanel(binding.controlPanel)
    val simulationNamePanel = SimulationNamePanel(binding.simulationNamePanel)
    val drawModePanel = DrawModePanel(binding.drawModePanel)
    val statisticPanel = StatisticPanel(binding.statisticsPanel)

    fun setup() {
        controlPanel.setupPlayPauseButton(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel,
            cellularFieldController = cellularFieldController
        )
        controlPanel.setupEnableDrawModeButton(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel
        )
        controlPanel.setupShowStatisticsPaneButton(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel
        )
        controlPanel.setupSaveButton()


        drawModePanel.setup(
            viewModel = cellularFieldFragmentViewModel,
        )

        statisticPanel.setup(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel,
            cellularFieldController = cellularFieldController
        )
        statisticPanel.setupBarChart()
        statisticPanel.configBarChart()
    }

    fun openPanel() {
        showPane(binding.controlPanel.root)
        showPane(binding.simulationNamePanel.root)
    }

    fun closePanel() {
        hidePane(binding.controlPanel.root)
        hidePane(binding.simulationNamePanel.root)
    }

    fun showStatisticsPane() {
        showPane(binding.statisticsPanel.root)
    }

    fun hideStatisticsPane() {
        hidePane(binding.statisticsPanel.root)
    }

    fun showDrawModeSlidersPane() {
        showPane(binding.drawModePanel.root)
    }

    fun hideDrawModeSlidersPane() {
        hidePane(binding.drawModePanel.root)
    }

    private fun showPane(pane: View) {
        if (pane.isVisible) return

        val root = binding.root
        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(pane.id, View.VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)
    }

    private fun hidePane(pane: View) {
        if (pane.isGone) return

        val root = binding.root
        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(pane.id, View.GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)
    }
}