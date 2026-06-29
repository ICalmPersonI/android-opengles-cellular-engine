package com.calmperson.rule_registry.rule_view_fragment.impl.panel

import android.content.Context
import android.content.res.ColorStateList
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleSnapshotControlPanelBinding
import com.google.android.material.R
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

    init {
        binding.redoButton.setBackgroundColor(context.getColorFromAttr(R.attr.colorPrimarySurface))
        binding.redoButton.iconTint = ColorStateList.valueOf(context.getColorFromAttr(R.attr.colorOnPrimary))
        binding.undoButton.setBackgroundColor(context.getColorFromAttr(R.attr.colorPrimarySurface))
        binding.undoButton.iconTint = ColorStateList.valueOf(context.getColorFromAttr(R.attr.colorOnPrimary))
    }

    fun showUndoButton() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.undoButton.visibility = VISIBLE
    }

    fun hideUndoButton() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.undoButton.visibility = GONE
    }

    fun showRedoButton() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.redoButton.visibility = VISIBLE
    }

    fun hideRedoButton() {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.redoButton.visibility = GONE
    }

    fun setOnUndoClickListener(listener: OnClickListener) {
        binding.undoButton.setOnClickListener(listener)
    }

    fun setOnRedoClickListener(listener: OnClickListener) {
        binding.redoButton.setOnClickListener(listener)
    }

    @ColorInt
    private fun Context.getColorFromAttr(@AttrRes attr: Int): Int {
        val typedValue = TypedValue()
        theme.resolveAttribute(attr, typedValue, true)
        return typedValue.data
    }


}