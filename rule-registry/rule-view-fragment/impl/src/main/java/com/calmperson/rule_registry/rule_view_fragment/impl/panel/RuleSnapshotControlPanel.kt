package com.calmperson.rule_registry.rule_view_fragment.impl.panel

import android.content.Context
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.util.AttributeSet
import android.view.LayoutInflater
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleSnapshotControlPanelBinding
import com.google.android.material.card.MaterialCardView

class RuleSnapshotControlPanel  @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : MaterialCardView(context, attrs)  {

    private val binding = RuleSnapshotControlPanelBinding.inflate(LayoutInflater.from(context), this)

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        addTransition(ChangeBounds())
        ordering = TransitionSet.ORDERING_TOGETHER
        duration = 200L
    }

    fun showUndo() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.undoButton.visibility = VISIBLE
    }

    fun hideUndo() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.undoButton.visibility = GONE
    }

    fun showRedo() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.redoButton.visibility = VISIBLE
    }

    fun hideRedo() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.redoButton.visibility = GONE
    }

    fun setOnUndoClickListener(listener: OnClickListener) {
        binding.undoButton.setOnClickListener(listener)
    }

    fun setOnRedoClickListener(listener: OnClickListener) {
        binding.redoButton.setOnClickListener(listener)
    }


}