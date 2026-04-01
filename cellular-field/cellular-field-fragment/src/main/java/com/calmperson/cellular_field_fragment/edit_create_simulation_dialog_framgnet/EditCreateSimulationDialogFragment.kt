package com.calmperson.cellular_field_fragment.edit_create_simulation_dialog_framgnet

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.calmperson.cellular_field_fragment.CellularFieldFragmentViewModel
import com.calmperson.cellular_field_fragment.databinding.EditCreateSimulationDialogFragmentBinding
import com.google.android.material.slider.RangeSlider

class EditCreateSimulationDialogFragment : DialogFragment() {

    private val viewmodel: CellularFieldFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private lateinit var binding: EditCreateSimulationDialogFragmentBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = EditCreateSimulationDialogFragmentBinding.inflate(inflater, container, false)

        with(binding) {
            gradientSlider.valueFrom = 0f
            gradientSlider.valueTo = 1f
            gradientSlider.stepSize = 0.01f
            gradientSlider.values = listOf(0f, 1f)

            applyBackgroundForGradientSlider(true)

            gradientSlider.addOnSliderTouchListener(object : RangeSlider.OnSliderTouchListener {
                override fun onStartTrackingTouch(slider: RangeSlider) {}
                override fun onStopTrackingTouch(slider: RangeSlider) {
                    applyBackgroundForGradientSlider(true)
                }
            })

            gradientSlider.addOnChangeListener { _, _, _ ->
                applyBackgroundForGradientSlider(false)
            }

        }

        binding.confirmButton.setOnClickListener {

        }
        binding.cancelButton.setOnClickListener {
            dismiss()
        }

        return binding.root
    }

    private fun EditCreateSimulationDialogFragmentBinding.applyBackgroundForGradientSlider(updateCellStatePicker: Boolean) {
        val values = gradientSlider.values
        val startFraction = values[0]
        val endFraction   = values[1]

        val (startColor, endColor) = lerp(startFraction, endFraction)
        gradientSliderBackground.background = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(startColor, endColor)
        )

        if (updateCellStatePicker) {
            cellStatePicker.setColors(startColor, endColor)
        }
    }

    private fun lerp(startFraction: Float, endFraction: Float): Pair<Int, Int> {
        val startColor = Color.HSVToColor(floatArrayOf(startFraction * 360f, 1f, 1f))
        val endColor = Color.HSVToColor(floatArrayOf(endFraction * 360f, 1f, 1f))

        return Pair(startColor, endColor)
    }
}