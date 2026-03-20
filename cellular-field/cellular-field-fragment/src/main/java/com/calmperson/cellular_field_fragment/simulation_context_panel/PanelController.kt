package com.calmperson.cellular_field_fragment.simulation_context_panel

import android.content.res.Configuration
import android.view.View
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.transition.TransitionManager
import com.calmperson.cellular_field_fragment.CellularFieldController
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelBinding

class PanelController(
    private val binding: SimulationContextPanelBinding,
    private val cellularFieldFragmentViewModel: CellularFieldFragmentViewModel,
    private val cellularFieldController: CellularFieldController
) {

    val controlPane = ControlPane(binding.controlPane)
    val simulationNamePane = SimulationNamePane(binding.simulationNamePane)
    val drawModePane = DrawModePane(binding.drawModePane)
    val statisticPane = StatisticPane(binding.statisticsPane)

    fun setup() {
        controlPane.setupPlayPauseButton(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel,
            cellularFieldController = cellularFieldController
        )
        controlPane.setupEnableDrawModeButton(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel
        )
        controlPane.setupShowDetailStatisticsPaneButton(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel
        )
        controlPane.setupSaveButton()


        drawModePane.setup(
            viewModel = cellularFieldFragmentViewModel,
        )

        statisticPane.setup(
            cellularFieldFragmentViewModel = cellularFieldFragmentViewModel,
            cellularFieldController = cellularFieldController
        )
        statisticPane.setupBarChart()
        statisticPane.configBarChart()
    }

    fun openPanel(configuration: Configuration) {
        val panel = binding.root
        if (panel.isVisible) return

        if (configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
            panel.post {
                panel.animate().translationYBy(panel.height.toFloat())
                    .setDuration(300)
                    .withStartAction { panel.visibility = View.VISIBLE }
                    .start()
            }
        } else if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            panel.post {
                panel.animate().translationXBy(-panel.width.toFloat())
                    .setDuration(300)
                    .withStartAction { panel.visibility = View.VISIBLE }
                    .start()
            }
        }
    }

    fun closePanel(configuration: Configuration) {
        val panel = binding.root
        if (panel.isGone) return

        if (configuration.orientation == Configuration.ORIENTATION_PORTRAIT) {
            panel.post {
                panel.animate().translationYBy(-panel.height.toFloat())
                    .setDuration(300)
                    .withEndAction { panel.visibility = View.GONE }
                    .start()
            }
        } else if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            panel.post {
                panel.animate().translationXBy(panel.width.toFloat())
                    .setDuration(300)
                    .withEndAction { panel.visibility = View.GONE }
                    .start()
            }
        }
    }

    fun showStatisticsPane() {
        showPane(binding.statisticsPane.root)
    }

    fun hideStatisticsPane() {
        hidePane(binding.statisticsPane.root)
    }

    fun showDrawModeSlidersPane() {
        showPane(binding.drawModePane.root)
    }

    fun hideDrawModeSlidersPane() {
        hidePane(binding.drawModePane.root)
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