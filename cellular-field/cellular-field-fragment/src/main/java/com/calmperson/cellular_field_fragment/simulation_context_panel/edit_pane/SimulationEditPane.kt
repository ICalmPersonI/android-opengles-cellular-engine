package com.calmperson.cellular_field_fragment.simulation_context_panel.edit_pane

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.transition.Fade
import androidx.transition.TransitionManager
import androidx.transition.TransitionSet
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelEditPaneBinding

class SimulationEditPane(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        duration = 250L
    }

    private val binding = SimulationContextPanelEditPaneBinding.inflate(LayoutInflater.from(context), this)

    fun setOnResetSimulationButtonClickListener(listener: (View) -> Unit) {
        binding.resetButton.setOnClickListener(listener)
    }

    fun setOnSaveSimulationButtonClickListener(listener: (View) -> Unit) {
        binding.saveButton.setOnClickListener(listener)
    }

    fun setOnDeleteButtonClickListener(listener: (View) -> Unit) {
        binding.deleteButton.setOnClickListener(listener)
    }

    fun setOnEditButtonClickListener(listener: (View) -> Unit) {
        binding.editButton.setOnClickListener(listener)
    }

    fun lockSaveButton() {
        TransitionManager.beginDelayedTransition(binding.saveButtonContainer, transitionSet)
        binding.saveButton.visibility = GONE
        binding.saveProgressIndicator.visibility = VISIBLE
    }

    fun unlockSaveButton() {
        TransitionManager.beginDelayedTransition(binding.saveButtonContainer, transitionSet)
        binding.saveButton.visibility = VISIBLE
        binding.saveProgressIndicator.visibility = GONE
    }

}