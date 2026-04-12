package com.calmperson.cellular_field_fragment.edit_create_simulation_dialog_framgnet

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.transition.TransitionManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.calmperson.cellular_field_fragment.color_picker_dialog_fragment.ColorPickerDialogFragment
import com.calmperson.cellular_field_fragment.databinding.EditCreateSimulationDialogFragmentBinding
import com.calmperson.resources.R
import com.calmperson.spatial_grid.api.InitialContent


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

            colorfulRangeSlider.slider.addOnChangeListener { _, _, _ ->
                applyBackgroundForGradientSlider()
            }
            applyBackgroundForGradientSlider()
        }

        setupTextInputLayouts()
        setupButtons()

        binding.cellStatePicker.setOnItemClickListener {
            val dialog = ColorPickerDialogFragment()
            dialog.show(parentFragmentManager, ColorPickerDialogFragment::class.simpleName)
        }

        val items = intArrayOf(16, 32, 64, 128, 256, 512, 1024, 2046, 4096, 8192).map { it.toString() }.toTypedArray()
        binding.heightAutoCompleteTextView.setSimpleItems(items)
        binding.widthAutoCompleteTextView.setSimpleItems(items)

        binding.ruleSelectorAutoCompleteTextView.setSimpleItems(arrayOf("Game of Life", "Vote"))
        binding.fieldInitialContentSelectorAutoCompleteTextView.setSimpleItems(InitialContent.entries.map(InitialContent::toString).toTypedArray())

        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    private fun EditCreateSimulationDialogFragmentBinding.applyBackgroundForGradientSlider() {
        val values = colorfulRangeSlider.slider.values
        val startFraction = values[0]
        val endFraction   = values[1]

        val (startColor, endColor) = lerp(startFraction, endFraction)
        colorfulRangeSlider.setTrackBackground(GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(startColor, endColor)
        ))

        cellStatePicker.setColors(startColor, endColor)
    }

    private fun lerp(startFraction: Float, endFraction: Float): Pair<Int, Int> {
        val startColor = Color.HSVToColor(floatArrayOf(startFraction * 360f, 1f, 1f))
        val endColor = Color.HSVToColor(floatArrayOf(endFraction * 360f, 1f, 1f))
        return Pair(startColor, endColor)
    }

    private fun setupButtons() {
        binding.confirmButton.setOnClickListener {
            val name = binding.simulationNameTextInputEditText.text
            if (name == null || name.isBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.simulationNameTextInputLayout.isErrorEnabled = true
                binding.simulationNameTextInputLayout.error = requireContext().resources.getString(R.string.empty_simulation_name_field_error)
                return@setOnClickListener
            }

            val width = binding.widthAutoCompleteTextView.text
            if (width.isBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.widthTextInputLayout.isErrorEnabled = true
                binding.widthTextInputLayout.error = requireContext().resources.getString(R.string.empty_width_field)
                return@setOnClickListener
            }

            val height = binding.heightAutoCompleteTextView.text
            if (height.isBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.heightTextInputLayout.isErrorEnabled = true
                binding.heightTextInputLayout.error = requireContext().resources.getString(R.string.empty_height_field)
                return@setOnClickListener
            }

            val rule = binding.ruleSelectorAutoCompleteTextView.text
            if (rule.isBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.ruleSelectorTextInputLayout.isErrorEnabled = true
                binding.ruleSelectorTextInputLayout.error = requireContext().resources.getString(R.string.empty_rule_selector_field)
                return@setOnClickListener
            }

            val fieldInitialContent = binding.fieldInitialContentSelectorAutoCompleteTextView.text
            if (fieldInitialContent.isBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.fieldInitialContentSelectorTextInputLayout.isErrorEnabled = true
                binding.fieldInitialContentSelectorTextInputLayout.error = requireContext().resources.getString(R.string.empty_rule_selector_field)
                return@setOnClickListener
            }

            viewmodel.submitCreateSimulationEvent(
                name = name.toString(),
                width = width.toString().toInt(),
                height = height.toString().toInt(),
                fieldInitialContent = InitialContent.valueOf(fieldInitialContent.toString())
            )

            dismiss()
        }

        binding.cancelButton.setOnClickListener {
            dismiss()
        }
    }

    private fun setupTextInputLayouts() {
        binding.simulationNameTextInputEditText.addTextChangedListener { text ->
            if (!binding.simulationNameTextInputLayout.isErrorEnabled) return@addTextChangedListener
            if (text != null && text.isNotBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.simulationNameTextInputLayout.isErrorEnabled = false
                binding.simulationNameTextInputLayout.error = null
            }
        }

        binding.widthAutoCompleteTextView.addTextChangedListener { text ->
            if (!binding.widthTextInputLayout.isErrorEnabled) return@addTextChangedListener
            if (text != null && text.isNotBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.widthTextInputLayout.isErrorEnabled = false
                binding.widthTextInputLayout.error = null
            }
        }

        binding.heightAutoCompleteTextView.addTextChangedListener { text ->
            if (!binding.heightTextInputLayout.isErrorEnabled) return@addTextChangedListener
            if (text != null && text.isNotBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.heightTextInputLayout.isErrorEnabled = false
                binding.heightTextInputLayout.error = null
            }
        }

        binding.ruleSelectorAutoCompleteTextView.addTextChangedListener { text ->
            if (!binding.ruleSelectorTextInputLayout.isErrorEnabled) return@addTextChangedListener
            if (text != null && text.isNotBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.ruleSelectorTextInputLayout.isErrorEnabled = false
                binding.ruleSelectorTextInputLayout.error = null
            }
        }

        binding.fieldInitialContentSelectorAutoCompleteTextView.addTextChangedListener { text ->
            if (!binding.fieldInitialContentSelectorTextInputLayout.isErrorEnabled) return@addTextChangedListener
            if (text != null && text.isNotBlank()) {
                TransitionManager.beginDelayedTransition(binding.root)
                binding.fieldInitialContentSelectorTextInputLayout.isErrorEnabled = false
                binding.fieldInitialContentSelectorTextInputLayout.error = null
            }
        }
    }
}