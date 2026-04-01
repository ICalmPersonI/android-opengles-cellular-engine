package com.calmperson.cellular_field_fragment.simulation_context_panel.draw_mode_pane

import android.content.Context
import android.os.Parcel
import android.os.Parcelable
import android.transition.TransitionManager
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.ConstraintSet
import com.calmperson.cellular_field_fragment.databinding.SimulationContextPanelDrawModePaneBinding
import kotlinx.coroutines.flow.MutableStateFlow

class DrawModePane @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val binding = SimulationContextPanelDrawModePaneBinding.inflate(LayoutInflater.from(context), this, true)

    private var isCellStatePickerOpen = false

    init {
        binding.cellBrushSizeSlider.valueFrom = 1f
        binding.cellBrushSizeSlider.valueTo = 10f
        binding.cellBrushSizeSlider.stepSize = 1f
        binding.cellBrushSizeSlider.value = 1f
        scaleCellBrushSliderView()

        if (isCellStatePickerOpen) {
            showCellStatePicker()
        } else {
            hideCellStatePicker()
        }

        binding.cellStateContainer.setOnClickListener {
            if (isCellStatePickerOpen) {
                hideCellStatePicker()
            } else {
                showCellStatePicker()
            }
        }
    }

    override fun onSaveInstanceState(): Parcelable {
        val superState = super.onSaveInstanceState()
        val savedState = SavedState(superState)
        savedState.isCellStatePickerOpen = if (isCellStatePickerOpen) 1 else 0
        return savedState
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state is SavedState) {
            super.onRestoreInstanceState(state.superState)
            isCellStatePickerOpen = state.isCellStatePickerOpen == 1
            if (isCellStatePickerOpen) {
                showCellStatePicker()
            } else {
                hideCellStatePicker()
            }
        } else {
            super.onRestoreInstanceState(state)
        }
    }

    fun isCellStatePickerPanelOpen(): Boolean {
        return isCellStatePickerOpen
    }

    fun setStateFlowForCellBrushSideSlider(flow: MutableStateFlow<Int>) {
        binding.cellBrushSize = flow
    }

    fun setStateFlowForCellStatePickerValue(flow: MutableStateFlow<Pair<Int, Int>>) {
        binding.cellStatePickerItemValue = flow
    }

    fun setOnCellStatePickerItemListener(listener: (UByte) -> Unit) {
        binding.cellStatePicker.setOnItemClickListener(listener)
    }

    fun scaleCellBrushSliderView() {
        val min = binding.cellBrushSizeSlider.valueFrom - 1
        val max = binding.cellBrushSizeSlider.valueTo
        val scaleFactor = ((binding.cellBrushSizeSlider.value - min) / (max - min))
        binding.cellBrushSizeSliderView.scaleX = scaleFactor
        binding.cellBrushSizeSliderView.scaleY = scaleFactor
    }


    private fun showCellStatePicker() {
        val root = this
        val panel = binding.cellStatePicker
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)
        panel.visibility = VISIBLE
        isCellStatePickerOpen = true
    }

    private fun hideCellStatePicker() {
        val root = this
        val panel = binding.cellStatePicker
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)
        panel.visibility = GONE
        isCellStatePickerOpen = false
    }

    internal class SavedState : BaseSavedState {
        var isCellStatePickerOpen: Int = 0

        constructor(superState: Parcelable?) : super(superState)
        private constructor(parcel: Parcel) : super(parcel) {
            isCellStatePickerOpen = parcel.readInt()
        }

        override fun writeToParcel(out: Parcel, flags: Int) {
            super.writeToParcel(out, flags)
            out.writeInt(isCellStatePickerOpen)
        }

        companion object {
            @JvmField
            val CREATOR: Parcelable.Creator<SavedState> =
                object : Parcelable.Creator<SavedState> {
                    override fun createFromParcel(parcel: Parcel) = SavedState(parcel)
                    override fun newArray(size: Int) = arrayOfNulls<SavedState?>(size)
                }
        }
    }

}