package com.calmperson.cellular_field_fragment

import android.transition.TransitionManager
import android.view.View
import androidx.constraintlayout.widget.ConstraintSet
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.calmperson.cellular_field_fragment.databinding.SimulationActionBarBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ActionBarController(
    private val fragment: CellularFieldFragment,
    private val binding: SimulationActionBarBinding,
    private val cellularFieldController: CellularFieldController,
    private val fragmentViewModel: CellularFieldFragmentViewModel,
    private val viewStateViewModel: ViewStateViewModel,
) {

    init {
        binding.playPauseButton.setOnClickListener {
            val simId = fragmentViewModel.selectedSimulation.value?.id
            val simulationRuntimeController = cellularFieldController.simulationRuntimeController
            if (simId == null || simulationRuntimeController == null) return@setOnClickListener
            cellularFieldController.coroutineScope?.launch {
                val isActive = simulationRuntimeController.isActive(simId)
                if (isActive) {
                    simulationRuntimeController.stop(simId)
                    withContext(Dispatchers.Main) { updatePlayPauseIcon(play = true) }
                } else {
                    simulationRuntimeController.start(simId, CellularFieldController.DEFAULT_TILE_SIZE)
                    withContext(Dispatchers.Main) { updatePlayPauseIcon(play = false) }
                }
            }
        }

        observeSelectedSimulation()
    }

    fun updatePlayPauseIcon(play: Boolean) = with(binding.playPauseButton) {
        icon = if (play) {
            ResourcesCompat.getDrawable(resources, R.drawable.play, null)
        } else {
            ResourcesCompat.getDrawable(resources, R.drawable.pause, null)
        }
    }

    private fun observeSelectedSimulation() = with(fragment) {
        viewLifecycleOwner.lifecycle.coroutineScope.launch {
            repeatOnLifecycle(Lifecycle.State.RESUMED) {
                fragmentViewModel.selectedSimulation.onEach { simulation ->
                    if (simulation == null) {
                        hidePanel()
                    } else {
                        showPanel()
                    }
                }.launchIn(this)
            }
        }
    }

    private fun showPanel() {
        val root = binding.root
        val panel = binding.materialButtonGroup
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

    private fun hidePanel() {
        val root = binding.root
        val panel = binding.materialButtonGroup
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