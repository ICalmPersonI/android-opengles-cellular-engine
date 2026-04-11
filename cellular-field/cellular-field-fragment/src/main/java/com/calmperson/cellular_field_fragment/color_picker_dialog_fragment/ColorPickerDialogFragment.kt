package com.calmperson.cellular_field_fragment.color_picker_dialog_fragment

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.calmperson.cellular_field_fragment.databinding.ColorPickerDialogFragmentBinding
import com.google.android.material.slider.Slider

class ColorPickerDialogFragment : DialogFragment() {

    companion object {
        private val RED_SLIDER_TRACK_COLOR = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                Color.valueOf(0f, 0f, 0f).toArgb(),
                Color.valueOf(1f, 0f, 0.3f).toArgb()
            )
        )
        private val GREEN_SLIDER_TACK_COLOR = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                Color.valueOf(0f, 0f, 0f).toArgb(),
                Color.valueOf(0f, 1f, 0.3f).toArgb()
            )
        )
        private val BLUE_SLIDER_TACK_COLOR = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                Color.valueOf(0f, 0f, 0f).toArgb(),
                Color.valueOf(0.3f, 0.3f, 1f).toArgb()
            )
        )
        private val ALPHA_SLIDER_TACK_COLOR = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                Color.valueOf(0f, 0f, 0f, 0.2f).toArgb(),
                Color.valueOf(0f, 0f, 0f, 1f).toArgb()
            )
        )
    }

    private lateinit var binding: ColorPickerDialogFragmentBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = ColorPickerDialogFragmentBinding.inflate(inflater, container, false)

        binding.redSlider.slider.setup()
        binding.redSlider.setTrackBackground(RED_SLIDER_TRACK_COLOR)
        binding.greenSlider.slider.setup()
        binding.greenSlider.setTrackBackground(GREEN_SLIDER_TACK_COLOR)
        binding.blueSlider.slider.setup()
        binding.blueSlider.setTrackBackground(BLUE_SLIDER_TACK_COLOR)
        binding.alphaSlider.slider.setup()
        binding.alphaSlider.setTrackBackground(ALPHA_SLIDER_TACK_COLOR)
        binding.alphaSlider.slider.value = 1f

        binding.cancelButton.setOnClickListener {
            dismiss()
        }

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    private fun Slider.setup() {
        valueFrom = 0f
        valueTo = 1f
        stepSize = 0.01f

        addOnChangeListener { _, _, _ ->
            val r = binding.redSlider.slider.value
            val g = binding.greenSlider.slider.value
            val b = binding.blueSlider.slider.value
            val a = binding.alphaSlider.slider.value

            val color = Color.valueOf(r, g, b, a)
            binding.colorView.setCardBackgroundColor(color.toArgb())
        }
    }
}