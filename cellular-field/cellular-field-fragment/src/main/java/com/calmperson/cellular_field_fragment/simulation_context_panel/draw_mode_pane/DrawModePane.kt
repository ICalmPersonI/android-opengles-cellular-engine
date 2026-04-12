package com.calmperson.cellular_field_fragment.simulation_context_panel.draw_mode_pane

import android.content.Context
import android.graphics.Color
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.graphics.ColorUtils
import androidx.lifecycle.findViewTreeLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelDrawModePaneBinding
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class DrawModePane @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    companion object {
        private val TAG = DrawModePane::class.simpleName
    }

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        addTransition(ChangeBounds())
        ordering = TransitionSet.ORDERING_TOGETHER
        duration = 300L
    }

    private val binding = SimulationContextPanelDrawModePaneBinding.inflate(LayoutInflater.from(context), this)

    val cellStatePicker = binding.cellStatePicker
    val cellBrushSizeSlider = binding.cellBrushSizeSlider
    val cellBrushStateValueContainer = binding.cellBrushValueContainer

    private var _isCellStatePickerOpen = false
    val isCellStatePickerOpen: Boolean
        get() = _isCellStatePickerOpen

    fun bindCellBrushValueFlowStateFlow(stateFlow: MutableStateFlow<Pair<Int, Int>>) {
        val container = binding.cellBrushValueContainer
        val textView = binding.cellBrushSizeValue
        post {
            val viewLifecycleOwner = container.findViewTreeLifecycleOwner()?.lifecycleScope
            viewLifecycleOwner?.let { owner ->
                stateFlow.onEach { value ->
                    val (state, color) = value
                    container.setCardBackgroundColor(color)

                    textView.text = state.toString()

                    val isDark = ColorUtils.calculateLuminance(color) < 0.5
                    val textColor = if (!isDark || color == Color.TRANSPARENT) Color.BLACK else Color.WHITE
                    textView.setTextColor(textColor)

                    binding.cellBrushSizeSlider.cellBrushSizeViewColor(color)
                }.catch {
                    Log.e(TAG, "", it)
                }.launchIn(owner)
            } ?: run {
                throw IllegalStateException("ViewLifecycleOwner is null")
            }
        }
    }

    fun setOnCellStatePickerItemClickListener(listener: (UByte) -> Unit) {
        binding.cellStatePicker.setOnItemClickListener(listener)
    }

    fun showCellStatePicker(root: ViewGroup) {
        TransitionManager.beginDelayedTransition(root, transitionSet)
        binding.cellStatePickerContainer.visibility = VISIBLE

        _isCellStatePickerOpen = true
    }

    fun hideCellStatePicker(root: ViewGroup) {
        TransitionManager.beginDelayedTransition(root, transitionSet)
        binding.cellStatePickerContainer.visibility = GONE

        _isCellStatePickerOpen = false
    }

}