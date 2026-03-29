package com.calmperson.cellular_field_fragment.celluar_field_context_panel

import android.content.Context
import android.os.Parcel
import android.os.Parcelable
import android.transition.TransitionManager
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintSet
import com.calmperson.cellular_field_fragment.databinding.CellularFieldContextPanelBinding
import kotlinx.coroutines.flow.MutableStateFlow

class CellularFieldContextPanel @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : FrameLayout(context, attrs) {

    private val binding = CellularFieldContextPanelBinding.inflate(LayoutInflater.from(context), this, true)

    private var isDrawModePanelOpen = false
    private var isSettingsPanelOpen = false

    init {
        binding.drawModePanel.cellBrushSizeSlider.valueFrom = 1f
        binding.drawModePanel.cellBrushSizeSlider.valueTo = 10f
        binding.drawModePanel.cellBrushSizeSlider.stepSize = 1f
        binding.drawModePanel.cellBrushSizeSlider.value = 1f
        scaleCellBrushSliderView()

        hideSettingsPanel()
        hideDrawModePanel()
    }

    override fun onSaveInstanceState(): Parcelable {
        val superState = super.onSaveInstanceState()
        val savedState = SavedState(superState)
        savedState.isDrawModePanelOpen = if (isDrawModePanelOpen) 1 else 0
        savedState.isSettingsPanelOpen = if (isSettingsPanelOpen) 1 else 0
        return savedState
    }

    override fun onRestoreInstanceState(state: Parcelable?) {
        if (state is SavedState) {
            super.onRestoreInstanceState(state.superState)
            isDrawModePanelOpen = state.isDrawModePanelOpen == 1
            isSettingsPanelOpen = state.isSettingsPanelOpen == 1
            if (isDrawModePanelOpen) {
                showDrawModePanel()
            } else {
                hideSettingsPanel()
            }
            if (isSettingsPanelOpen) {
                showSettingsPanel()
            } else {
                hideSettingsPanel()
            }
        } else {
            super.onRestoreInstanceState(state)
        }
    }

    fun isDrawModePanelOpen(): Boolean {
        return isDrawModePanelOpen
    }

    fun isSettingsPanelOpen(): Boolean {
        return isSettingsPanelOpen
    }

    fun setStateFlowForCellBrushSideSlider(flow: MutableStateFlow<Int>) {
        binding.drawModePanel.cellBrushSize = flow
    }

    fun scaleCellBrushSliderView() {
        val min = binding.drawModePanel.cellBrushSizeSlider.valueFrom - 1
        val max = binding.drawModePanel.cellBrushSizeSlider.valueTo
        val scaleFactor = ((binding.drawModePanel.cellBrushSizeSlider.value - min) / (max - min))
        binding.drawModePanel.cellBrushSizeSliderView.scaleX = scaleFactor
        binding.drawModePanel.cellBrushSizeSliderView.scaleY = scaleFactor
    }


    fun showDrawModePanel() {
        val root = binding.root
        val panel = binding.drawModePanel.root
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = VISIBLE
            isDrawModePanelOpen = true
        }
    }

    fun hideDrawModePanel() {
        val root = binding.root
        val panel = binding.drawModePanel.root
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = GONE
            isDrawModePanelOpen = false
        }
    }

    fun showSettingsPanel() {
        val root = binding.root
        val panel = binding.settingsPanel.root
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, VISIBLE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = VISIBLE
            isSettingsPanelOpen = true
        }
    }

    fun hideSettingsPanel() {
        val root = binding.root
        val panel = binding.settingsPanel.root
        TransitionManager.endTransitions(root)

        val constraintSet = ConstraintSet()
        constraintSet.clone(root)

        constraintSet.setVisibility(panel.id, GONE)
        TransitionManager.beginDelayedTransition(root)
        constraintSet.applyTo(root)

        root.post {
            panel.visibility = GONE
            isDrawModePanelOpen = false
        }
    }


    internal class SavedState : BaseSavedState {
        var isDrawModePanelOpen: Int = 0
        var isSettingsPanelOpen: Int = 0

        constructor(superState: Parcelable?) : super(superState)
        private constructor(parcel: Parcel) : super(parcel) {
            isDrawModePanelOpen = parcel.readInt()
            isSettingsPanelOpen = parcel.readInt()
        }

        override fun writeToParcel(out: Parcel, flags: Int) {
            super.writeToParcel(out, flags)
            out.writeInt(isSettingsPanelOpen)
            out.writeInt(isDrawModePanelOpen)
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