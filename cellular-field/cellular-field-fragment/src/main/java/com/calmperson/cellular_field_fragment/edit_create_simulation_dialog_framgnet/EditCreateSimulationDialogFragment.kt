package com.calmperson.cellular_field_fragment.edit_create_simulation_dialog_framgnet

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.calmperson.cellular_field_fragment.color_picker_dialog_fragment.ColorPickerDialogFragment
import com.calmperson.cellular_field_fragment.databinding.EditCreateSimulationDialogFragmentBinding
import com.google.android.material.slider.RangeSlider

class EditCreateSimulationDialogFragment : DialogFragment() {

    private val viewmodel: EditCreateSimulationDialogFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private lateinit var binding: EditCreateSimulationDialogFragmentBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = EditCreateSimulationDialogFragmentBinding.inflate(inflater, container, false)

        with(binding) {
            colorfulRangeSlider.slider.valueFrom = 0f
            colorfulRangeSlider.slider.valueTo = 1f
            colorfulRangeSlider.slider.stepSize = 0.01f
            colorfulRangeSlider.slider.values = listOf(0f, 1f)

            applyBackgroundForGradientSlider(true)

            colorfulRangeSlider.slider.addOnSliderTouchListener(object : RangeSlider.OnSliderTouchListener {
                override fun onStartTrackingTouch(slider: RangeSlider) {}
                override fun onStopTrackingTouch(slider: RangeSlider) {
                    applyBackgroundForGradientSlider(true)
                }
            })

            colorfulRangeSlider.slider.addOnChangeListener { _, _, _ ->
                applyBackgroundForGradientSlider(false)
            }

        }

        binding.confirmButton.setOnClickListener {

        }
        binding.cancelButton.setOnClickListener {
            dismiss()
        }

        binding.cellStatePicker.setOnItemClickListener {
            val dialog = ColorPickerDialogFragment()
            dialog.show(parentFragmentManager, ColorPickerDialogFragment::class.simpleName)
        }

        val items = intArrayOf(16, 32, 64, 128, 256, 512, 1024, 2046, 4096, 8192).map { it.toString() }.toTypedArray()
        binding.heightAutoCompleteTextView.setSimpleItems(items)
        binding.widthAutoCompleteTextView.setSimpleItems(items)

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    private fun EditCreateSimulationDialogFragmentBinding.applyBackgroundForGradientSlider(updateCellStatePicker: Boolean) {
        val values = colorfulRangeSlider.slider.values
        val startFraction = values[0]
        val endFraction   = values[1]

        val (startColor, endColor) = lerp(startFraction, endFraction)
        colorfulRangeSlider.setTrackBackground(GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(startColor, endColor)
        ))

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