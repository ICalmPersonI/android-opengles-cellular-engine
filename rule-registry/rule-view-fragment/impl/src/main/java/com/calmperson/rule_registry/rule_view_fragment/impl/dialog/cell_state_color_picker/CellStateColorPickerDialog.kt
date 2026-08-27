package com.calmperson.rule_registry.rule_view_fragment.impl.dialog.cell_state_color_picker

import android.content.DialogInterface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.marginBottom
import androidx.core.view.marginTop
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.flowWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.calmperson.rule_registry.rule_view_fragment.impl.colorful_slider.ColorfulRangeSlider
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.CellStateColorPickerDialogBinding
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.cell_state_color_picker.CellStateColorPickerDialogViewModel.Companion.LINEAR_GRADIENT_VALUE_FROM
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.cell_state_color_picker.CellStateColorPickerDialogViewModel.Companion.LINEAR_GRADIENT_VALUE_STEP_SIZE
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.cell_state_color_picker.CellStateColorPickerDialogViewModel.Companion.LINEAR_GRADIENT_VALUE_TO
import com.calmperson.rule_registry.rule_view_fragment.impl.dialog.color_picker.ColorPickerDialogFragment
import com.calmperson.api.gl.color.Color.Companion.argbToColor
import com.calmperson.rule_registry.rule_view_fragment.impl.RuleViewFragmentViewModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@AndroidEntryPoint
class CellStateColorPickerDialog : BottomSheetDialogFragment() {

    companion object {
        val TAG = CellStateColorPickerDialog::class.simpleName
    }

    private val viewmodel: CellStateColorPickerDialogViewModel by viewModels()
    private val parentViewmodel: RuleViewFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private var _binding: CellStateColorPickerDialogBinding? = null
    private val binding: CellStateColorPickerDialogBinding
        get() = _binding ?: throw IllegalStateException()

    override fun onStart() {
        super.onStart()

        fun View.totalHeight(): Int = height + marginTop + marginBottom

        val dialog = dialog as? BottomSheetDialog ?: return
        val bottomSheet = dialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet) ?: return
        val behavior = BottomSheetBehavior.from(bottomSheet)

        val contentHeight = binding.root.height
        val parentHeight = (bottomSheet.parent as? View)?.height ?: 0

        binding.root.post {
            if (contentHeight > 0 && parentHeight > 0) {
                if (contentHeight <= parentHeight) {
                    behavior.state = BottomSheetBehavior.STATE_EXPANDED
                } else {
                    behavior.peekHeight =  binding.cellStateTableLabel.totalHeight()
                    behavior.state = BottomSheetBehavior.STATE_COLLAPSED
                }
            }
        }
    }


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = CellStateColorPickerDialogBinding.inflate(inflater, container, false)

        childFragmentManager.setFragmentResultListener(ColorPickerDialogFragment.TAG, viewLifecycleOwner) { _, bundle ->
            val colorId = bundle.getInt(ColorPickerDialogFragment.Args.COLOR_ID)
            val color = bundle.getInt(ColorPickerDialogFragment.Args.ARGB_COLOR)
            viewmodel.updateCellStateTableAt(colorId, argbToColor(color))
        }

        viewmodel.set(parentViewmodel.rule.value?.cellStateColorTable ?: throw IllegalStateException())

        binding.cellStatePicker.setOnItemClickListener { id, color ->
            showColorPickerDialogFragment(id, color)
        }

        observeLinearGradientSliderLeftValue()
        observeLinearGradientSliderRightValue()
        observeCellStateTable()

        binding.linearGradientRangeSlider.setup()

        return binding.root
    }

    override fun onDismiss(dialog: DialogInterface) {
        parentViewmodel.setCellStateTable(viewmodel.cellStateTable.value)
        super.onDismiss(dialog)
    }

    private fun observeLinearGradientSliderLeftValue() {
        viewmodel.linearGradientRangeSliderLeftValue
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                val (left, right) = binding.linearGradientRangeSlider.values

                if (left != value) {
                    binding.linearGradientRangeSlider.setLeftValue(value)
                }

                val (startColor, endColor) = viewmodel.lerp(left, right)
                binding.linearGradientRangeSlider.setTrackBackground(
                    GradientDrawable(
                        GradientDrawable.Orientation.LEFT_RIGHT,
                        intArrayOf(startColor.argb(), endColor.argb())
                    )
                )
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeLinearGradientSliderRightValue() {
        viewmodel.linearGradientRangeSliderRightValue
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { value ->
                val (left, right) = binding.linearGradientRangeSlider.values

                if (right != value) {
                    binding.linearGradientRangeSlider.setRightValue(value)
                }

                val (startColor, endColor) =  viewmodel.lerp(left, right)
                binding.linearGradientRangeSlider.setTrackBackground(
                    GradientDrawable(
                        GradientDrawable.Orientation.LEFT_RIGHT,
                        intArrayOf(startColor.argb(), endColor.argb())
                    )
                )
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun observeCellStateTable() {
        viewmodel.cellStateTable
            .flowWithLifecycle(viewLifecycleOwner.lifecycle, Lifecycle.State.STARTED)
            .onEach { table ->
                binding.cellStatePicker.update(table.getAsArgb())
            }.launchIn(viewLifecycleOwner.lifecycleScope)
    }

    private fun ColorfulRangeSlider.setup(){
        setBounds(
            valueFrom = LINEAR_GRADIENT_VALUE_FROM,
            valueTo = LINEAR_GRADIENT_VALUE_TO,
            stepSize = LINEAR_GRADIENT_VALUE_STEP_SIZE
        )

        setLeftValue(LINEAR_GRADIENT_VALUE_FROM)
        setRightValue(LINEAR_GRADIENT_VALUE_TO)

        addOnChangeListener { _, fromUser ->
            if (!fromUser) return@addOnChangeListener

            val (left, right) = values
            viewmodel.setLinearGradientRangeSliderLeftValue(left)
            viewmodel.setLinearGradientRangeSliderRightValue(right)

            val (startColor, endColor) = viewmodel.lerp(left, right)
            viewmodel.updateCellStateTable(startColor, endColor)
        }
    }

    private fun showColorPickerDialogFragment(colorId: Int, argbColor: Int) {
        val dialog = ColorPickerDialogFragment()

        dialog.arguments = Bundle().apply {
            putInt(ColorPickerDialogFragment.Args.COLOR_ID, colorId)
            putInt(ColorPickerDialogFragment.Args.ARGB_COLOR, argbColor)
        }
        dialog.show(childFragmentManager, ColorPickerDialogFragment.TAG)
    }

}