package com.calmperson.cellular_field_fragment.dialog_fragment.color_picker

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.cellular_field_fragment.databinding.ColorPickerDialogFragmentBinding
import com.calmperson.resources.R
import com.google.android.material.slider.Slider
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.Locale
import kotlin.math.roundToInt

class ColorPickerDialogFragment : DialogFragment() {

    object Args {
        const val COLOR_ID = "color_id"
        const val COLOR = "color"
    }

    private lateinit var locale: Locale

    companion object {
        val TAG = ColorPickerDialogFragment::class.simpleName!!

        private const val SLIDER_VALUE_FORMATTER = "%.0f%%"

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

    private val viewModel: ColorPickerDialogFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private lateinit var binding: ColorPickerDialogFragmentBinding

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = ColorPickerDialogFragmentBinding.inflate(inflater, container, false)

        locale = requireContext().resources.configuration.locales.get(0)

        val args = requireArguments()
        viewModel.setColorId(args.getInt(Args.COLOR_ID))
        viewModel.setColor(args.getInt(Args.COLOR))

        binding.colorView.setOnClickListener {
            val description = context?.getString(
                R.string.color_view_details_description,
                (binding.alphaSlider.slider.value * 100).toInt(),
                (binding.redSlider.slider.value * 100).toInt(),
                (binding.greenSlider.slider.value * 100).toInt(),
                (binding.blueSlider.slider.value * 100).toInt()
            )

            binding.colorView.announceForAccessibility(description)
        }

        binding.redSlider.slider.setup()
        binding.redSlider.setTrackBackground(RED_SLIDER_TRACK_COLOR)

        binding.greenSlider.slider.setup()
        binding.greenSlider.setTrackBackground(GREEN_SLIDER_TACK_COLOR)

        binding.blueSlider.slider.setup()
        binding.blueSlider.setTrackBackground(BLUE_SLIDER_TACK_COLOR)

        binding.alphaSlider.slider.setup()
        binding.alphaSlider.setTrackBackground(ALPHA_SLIDER_TACK_COLOR)

        viewModel.color
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .filterNotNull().onEach { color ->
                val color = Color.valueOf(color)

                binding.colorView.setCardBackgroundColor(color.toArgb())

                binding.redSlider.slider.value = color.red().roundToStep(0.01f)
                binding.greenSlider.slider.value = color.green().roundToStep(0.01f)
                binding.blueSlider.slider.value = color.blue().roundToStep(0.01f)
                binding.alphaSlider.slider.value = color.alpha().roundToStep(0.01f)
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        binding.cancelButton.setOnClickListener {
            dismiss()
        }

        binding.confirmButton.setOnClickListener {
            val colorId = viewModel.colorId.value ?: return@setOnClickListener
            val color = viewModel.color.value ?: return@setOnClickListener

            val bundle = Bundle().apply {
                putInt(Args.COLOR_ID, colorId)
                putInt(Args.COLOR, color)
            }
            setFragmentResult(TAG, bundle)

            dismiss()
        }

        return binding.root
    }

    private fun Slider.setup() {
        valueFrom = 0f
        valueTo = 1f
        stepSize = 0.01f

        addOnChangeListener { _, _, fromUser ->
            if (!fromUser) return@addOnChangeListener

            val r = binding.redSlider.slider.value
            val g = binding.greenSlider.slider.value
            val b = binding.blueSlider.slider.value
            val a = binding.alphaSlider.slider.value

            val color = Color.valueOf(r, g, b, a).toArgb()
            viewModel.setColor(color)
        }

        setLabelFormatter { value: Float ->
            String.format(locale, SLIDER_VALUE_FORMATTER, value * 100f)
        }

    }

    private fun Float.roundToStep(step: Float): Float {
        return (this / step).roundToInt() * step
    }
}