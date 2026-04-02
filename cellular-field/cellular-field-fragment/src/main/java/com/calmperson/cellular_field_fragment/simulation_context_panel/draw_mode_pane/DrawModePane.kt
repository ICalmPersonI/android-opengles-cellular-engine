package com.calmperson.cellular_field_fragment.simulation_context_panel.draw_mode_pane

import android.content.Context
import android.transition.ChangeBounds
import android.transition.Fade
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelDrawModePaneBinding
import kotlinx.coroutines.flow.MutableStateFlow

class DrawModePane @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        addTransition(ChangeBounds())
        ordering = TransitionSet.ORDERING_TOGETHER
        duration = 300L
    }

    private val binding = SimulationContextPanelDrawModePaneBinding.inflate(LayoutInflater.from(context), this, true)
    val cellStatePicker = binding.cellStatePicker

    private var _isCellStatePickerOpen = false
    val isCellStatePickerOpen: Boolean
        get() = _isCellStatePickerOpen

    init {
        binding.cellBrushSizeSlider.valueFrom = 1f
        binding.cellBrushSizeSlider.valueTo = 10f
        binding.cellBrushSizeSlider.stepSize = 1f
        binding.cellBrushSizeSlider.value = 1f
        scaleCellBrushSliderView()
    }

    fun setStateFlowForCellBrushSideSlider(flow: MutableStateFlow<Int>) {
        binding.cellBrushSize = flow
    }

    fun setStateFlowForCellStatePickerValue(flow: MutableStateFlow<Pair<Int, Int>>) {
        binding.cellStatePickerItemValue = flow
    }

    fun setOnCellStatePickerItemClickListener(listener: (UByte) -> Unit) {
        binding.cellStatePicker.setOnItemClickListener(listener)
    }

    fun setOnCellStateViewClickListener(listener: OnClickListener) {
        binding.cellStateContainer.setOnClickListener(listener)
    }

    fun scaleCellBrushSliderView() {
        val min = binding.cellBrushSizeSlider.valueFrom - 1
        val max = binding.cellBrushSizeSlider.valueTo
        val scaleFactor = ((binding.cellBrushSizeSlider.value - min) / (max - min))
        binding.cellBrushSizeSliderView.scaleX = scaleFactor
        binding.cellBrushSizeSliderView.scaleY = scaleFactor
    }


    fun showCellStatePicker(root: ViewGroup) {
        TransitionManager.beginDelayedTransition(root, transitionSet)
        binding.cellStatePicker.visibility = VISIBLE

        _isCellStatePickerOpen = true
    }

    fun hideCellStatePicker(root: ViewGroup) {
        TransitionManager.beginDelayedTransition(root, transitionSet)
        binding.cellStatePicker.visibility = GONE

        _isCellStatePickerOpen = false
    }

}