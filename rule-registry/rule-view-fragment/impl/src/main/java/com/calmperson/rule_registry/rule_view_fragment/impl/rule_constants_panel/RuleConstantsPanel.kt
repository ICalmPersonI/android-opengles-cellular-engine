package com.calmperson.rule_registry.rule_view_fragment.impl.rule_constants_panel

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleConstantsPanelBinding
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleConstantsPanelItemBinding
import com.google.android.material.chip.Chip

class RuleConstantsPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    data class ChipScreenBounds(
        val left: Int, val top: Int, val right: Int, val bottom: Int, val cornerRadius: Float
    )

    private val binding = RuleConstantsPanelBinding.inflate(LayoutInflater.from(context), this)

    private var onConstantClickListener: ((name: String, bounds: ChipScreenBounds) -> Unit)? = null
    private var onRemoveIconClickListener: ((name: String) -> Unit)? = null

    fun setOnAddNewConstantChipClickListener(listener: OnClickListener) {
        binding.addNewConstantChip.setOnClickListener(listener)
    }

    fun setOnConstantClickListener(listener: (name: String, bounds: ChipScreenBounds) -> Unit) {
        onConstantClickListener = listener
    }

    fun setOnRemoveIconClickListener(listener: (name: String) -> Unit) {
        onRemoveIconClickListener = listener
    }

    fun update(constants: Map<String, UByte>?) {
        val lastIndex = binding.chipGroup.childCount - 1
        if (lastIndex > 0) {
            for (i in (lastIndex - 1) downTo 0) {
                binding.chipGroup.removeViewAt(i)
            }
        }

        val inflater = LayoutInflater.from(context)
        constants?.forEach { (name, value) ->
            val chip = RuleConstantsPanelItemBinding.inflate(inflater).apply {
                this.chip.text = context.getString(R.string.constant_name_value, name, value.toString())
                this.chip.isCheckable = false

                this.chip.setOnClickListener {
                    onConstantClickListener?.invoke(
                        name,
                        this.chip.screenBounds()
                    )
                }
                this.chip.setOnCloseIconClickListener {
                    onRemoveIconClickListener?.invoke(name)
                }
            }

            val insertIndex = binding.chipGroup.childCount - 1
            binding.chipGroup.addView(chip.root, insertIndex)
        }

    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()

        onConstantClickListener = null
        onRemoveIconClickListener = null
    }

    private fun Chip.screenBounds(): ChipScreenBounds {
        val location = IntArray(2)
        getLocationOnScreen(location)

        val viewX = location[0]
        val viewY = location[1]

        val visualRect = chipDrawable?.bounds ?: Rect()
        val cornerRadius = chipCornerRadius

        val left = viewX + visualRect.left
        val top = viewY + visualRect.top
        val right = viewX + visualRect.right
        val bottom = viewY + visualRect.bottom

        return ChipScreenBounds(left, top, right, bottom, cornerRadius)
    }
}