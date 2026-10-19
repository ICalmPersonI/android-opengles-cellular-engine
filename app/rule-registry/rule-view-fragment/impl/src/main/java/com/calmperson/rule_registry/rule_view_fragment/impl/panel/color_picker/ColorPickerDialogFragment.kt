package com.calmperson.rule_registry.rule_view_fragment.impl.panel.color_picker

import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.ColorUtils
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view_fragment.impl.colorful_slider.ColorfulSlider
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.ColorPickerDialogFragmentBinding
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.util.Locale
import kotlin.math.roundToInt
import androidx.core.graphics.drawable.toDrawable

class ColorPickerDialogFragment : DialogFragment() {

    object Args {
        const val ARGB_COLOR = "color"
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
        private val GREEN_SLIDER_TRACK_COLOR = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                Color.valueOf(0f, 0f, 0f).toArgb(),
                Color.valueOf(0f, 1f, 0.3f).toArgb()
            )
        )
        private val BLUE_SLIDER_TRACK_COLOR = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                Color.valueOf(0f, 0f, 0f).toArgb(),
                Color.valueOf(0.3f, 0.3f, 1f).toArgb()
            )
        )
        private val ALPHA_SLIDER_TRACK_COLOR = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(
                Color.valueOf(0f, 0f, 0f, 0.2f).toArgb(),
                Color.valueOf(0f, 0f, 0f, 1f).toArgb()
            )
        )

        private const val VALUE_FROM = 0f
        private const val VALUE_TO = 1f
        private const val STEP_SIZE = 0.01f
    }

    private val viewModel: ColorPickerDialogFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private var _binding: ColorPickerDialogFragmentBinding? = null
    private val binding: ColorPickerDialogFragmentBinding
        get() = _binding ?: throw IllegalStateException()

    override fun onStart() {
        super.onStart()
        dialog?.window?.setBackgroundDrawable(Color.TRANSPARENT.toDrawable())
        dialog?.window?.setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ColorPickerDialogFragmentBinding.inflate(inflater, container, false)

        locale = requireContext().resources.configuration.locales.get(0)

        binding.colorView.setOnClickListener {
            val description = context?.getString(
                R.string.color_view_details_description,
                (binding.alphaSlider.value * 100).toInt(),
                (binding.redSlider.value * 100).toInt(),
                (binding.greenSlider.value * 100).toInt(),
                (binding.blueSlider.value * 100).toInt()
            )
            binding.colorView.announceForAccessibility(description)
        }
        val colorViewBackground = Color.WHITE
        binding.colorViewBackground.setCardBackgroundColor(colorViewBackground)

        binding.redSlider.setup()
        binding.redSlider.setTrackBackground(RED_SLIDER_TRACK_COLOR)

        binding.greenSlider.setup()
        binding.greenSlider.setTrackBackground(GREEN_SLIDER_TRACK_COLOR)

        binding.blueSlider.setup()
        binding.blueSlider.setTrackBackground(BLUE_SLIDER_TRACK_COLOR)

        binding.alphaSlider.setup()
        binding.alphaSlider.setTrackBackground(ALPHA_SLIDER_TRACK_COLOR)

        viewModel.color
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .filterNotNull().onEach { argbInt ->
                val argb = Color.valueOf(argbInt)

                binding.colorHex.text = String.format("#%08X", argbInt)
                binding.colorHex.setTextColor(
                    getContrastingTextColor(
                        foregroundColor = argbInt,
                        backgroundColor = colorViewBackground
                    )
                )
                binding.colorView.setCardBackgroundColor(argbInt)

                binding.redSlider.setValue(argb.red().roundToStep(STEP_SIZE))
                binding.greenSlider.setValue(argb.green().roundToStep(STEP_SIZE))
                binding.blueSlider.setValue(argb.blue().roundToStep(STEP_SIZE))
                binding.alphaSlider.setValue(argb.alpha().roundToStep(STEP_SIZE))
            }.launchIn(viewLifecycleOwner.lifecycleScope)

        return binding.root
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)

        val color = viewModel.color.value

        val bundle = Bundle().apply {
            putInt(Args.ARGB_COLOR, color)
        }
        setFragmentResult(TAG, bundle)
    }

    private fun ColorfulSlider.setup() {
        setBounds(
            valueFrom = VALUE_FROM,
            valueTo = VALUE_TO,
            stepSize = STEP_SIZE
        )

        addOnChangeListener { _, fromUser ->
            if (!fromUser) return@addOnChangeListener

            val r = binding.redSlider.value
            val g = binding.greenSlider.value
            val b = binding.blueSlider.value
            val a = binding.alphaSlider.value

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

    private fun getContrastingTextColor(foregroundColor: Int, backgroundColor: Int): Int {
        val effectiveColor = ColorUtils.compositeColors(foregroundColor, backgroundColor)

        val contrastWithWhite = ColorUtils.calculateContrast(Color.WHITE, effectiveColor)
        val contrastWithBlack = ColorUtils.calculateContrast(Color.BLACK, effectiveColor)

        return if (contrastWithWhite > contrastWithBlack) Color.WHITE else Color.BLACK
    }

}