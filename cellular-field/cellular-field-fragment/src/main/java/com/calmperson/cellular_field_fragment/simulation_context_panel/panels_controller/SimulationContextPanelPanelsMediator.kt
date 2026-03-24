package com.calmperson.cellular_field_fragment.simulation_context_panel.panels_controller

import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.transition.TransitionManager
import com.calmperson.cellular_field_fragment.CellularFieldFragment
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.databinding.CellularFieldFragmentBinding
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class SimulationContextPanelPanelsMediator(
    private val binding: CellularFieldFragmentBinding,
    private val fragment: CellularFieldFragment,
    private val cellularFieldFragmentViewModel: CellularFieldFragmentViewModel
) {
    
    private val viewModel: SimulationContextPanelPanelsController by fragment.viewModels()

    init {
        observeSelectedSimulation()
        observeIsDrawModeEnabled()

        observeIsControlPanelOpen()
        observeIsStatisticsPanelOpen()
        observeIsEditPanelOpen()
        observeIsInfoPanelOpen()
        observeIsActionPanelOpen()
        observeIsDrawModePanelOpen()
        observeIsCellStatePickerPanelOpen()
    }


    private fun observeSelectedSimulation() {
        fragment.viewLifecycleOwner.lifecycle.coroutineScope.launch {
            fragment.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                cellularFieldFragmentViewModel.selectedSimulation.map { it != null }.onEach { isSelected ->
                    if (isSelected) {
                        viewModel.openControlPanel()
                    } else {
                        viewModel.closeControlPanel()
                    }
                }.launchIn(this)
            }
        }
    }

    private fun observeIsDrawModeEnabled() {
        fragment.viewLifecycleOwner.lifecycle.coroutineScope.launch {
            fragment.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                cellularFieldFragmentViewModel.isDrawModeEnabled.onEach { isEnabled ->
                    if (isEnabled) {
                        viewModel.openDrawModePanel()
                    } else {
                        viewModel.closeDrawModePanel()
                    }
                }.launchIn(this)
            }
        }
    }


    private fun observeIsControlPanelOpen() {
        fragment.viewLifecycleOwner.lifecycle.coroutineScope.launch {
            fragment.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.isControlPanelOpen.onEach { isOpen ->
                    if (isOpen) {
                        showPanel(binding.controlPanel.root)
                        showPanel(binding.simulationNamePanel.root)
                    } else {
                        hidePanel(binding.controlPanel.root)
                        hidePanel(binding.simulationNamePanel.root)
                    }
                }.launchIn(this)
            }
        }
    }

    private fun observeIsStatisticsPanelOpen() {
        fragment.viewLifecycleOwner.lifecycle.coroutineScope.launch {
            fragment.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.isStatisticsPanelOpen.onEach { isOpen ->
                    if (isOpen) {
                        showPanel(binding.statisticsPanel.root)
                        binding.controlPanel.showStatisticsPanelButton.isChecked = true
                    } else {
                        hidePanel(binding.statisticsPanel.root)
                        binding.controlPanel.showStatisticsPanelButton.isChecked = false
                    }
                }.launchIn(this)
            }
        }
    }

    private fun observeIsEditPanelOpen() {
        fragment.viewLifecycleOwner.lifecycle.coroutineScope.launch {
            fragment.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.isEditPanelOpen.onEach { isOpen ->
                    if (isOpen) {
                        binding.controlPanel.editSimulationPropertiesButton.isChecked = true
                    } else {
                        binding.controlPanel.editSimulationPropertiesButton.isChecked = false
                    }
                }.launchIn(this)
            }
        }
    }

    private fun observeIsInfoPanelOpen() {
        fragment.viewLifecycleOwner.lifecycle.coroutineScope.launch {
            fragment.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.isInfoPanelOpen.onEach { isOpen ->
                    if (isOpen) {
                        binding.controlPanel.simulationInformationButton.isChecked = true
                    } else {
                        binding.controlPanel.simulationInformationButton.isChecked = false
                    }
                }.launchIn(this)
            }
        }
    }

    private fun observeIsActionPanelOpen() {
        fragment.viewLifecycleOwner.lifecycle.coroutineScope.launch {
            fragment.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.isActionPanelOpen.onEach { isOpen ->
                    if (isOpen) {
                        showPanel(binding.actionPanel.root)
                        binding.controlPanel.showActionPanelButton.isChecked = true
                    } else {
                        hidePanel(binding.actionPanel.root)
                        binding.controlPanel.showActionPanelButton.isChecked = false
                    }
                }.launchIn(this)
            }
        }
    }

    private fun observeIsDrawModePanelOpen() {
        fragment.viewLifecycleOwner.lifecycle.coroutineScope.launch {
            fragment.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.isDrawModePanelOpen.onEach { isOpen ->
                    if (isOpen) {
                        showPanel(
                            root = binding.actionPanel.root,
                            panel = binding.actionPanel.drawModePanel.root
                        )
                        binding.actionPanel.enableDrawModeButton.isChecked = true
                    } else {
                        hidePanel(
                            root = binding.actionPanel.root,
                            panel = binding.actionPanel.drawModePanel.root
                        )
                        binding.actionPanel.enableDrawModeButton.isChecked = false
                    }
                }.launchIn(this)
            }
        }
    }

    private fun observeIsCellStatePickerPanelOpen() {
        fragment.viewLifecycleOwner.lifecycle.coroutineScope.launch {
            fragment.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                viewModel.isCellStatePickerPanelOpen.onEach { isOpen ->
                    if (isOpen) {
                        showPanel(
                            root = binding.actionPanel.root,
                            panel = binding.actionPanel.cellStatePickerPanel.root
                        )
                    } else {
                        hidePanel(
                            root = binding.actionPanel.root,
                            panel = binding.actionPanel.cellStatePickerPanel.root
                        )
                    }
                }.launchIn(this)
            }
        }
    }

    private fun showPanel(panel: View, root: ConstraintLayout = binding.root) {
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, View.VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        panel.post {
            panel.visibility = View.VISIBLE
        }
    }

    private fun hidePanel(panel: View, root: ConstraintLayout = binding.root) {
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, View.GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        panel.post {
            panel.visibility = View.GONE
        }
    }

}