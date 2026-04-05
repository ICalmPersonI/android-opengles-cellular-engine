package com.calmperson.cellular_field_fragment.list

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.calmperson.cellular_field_fragment.databinding.TwoLineListItemLayoutBinding

class TwoLineListItem @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {
    private val binding = TwoLineListItemLayoutBinding.inflate(LayoutInflater.from(context), this)

    init {
        val typedValue = TypedValue()
        context.theme.resolveAttribute(
            android.R.attr.selectableItemBackground,
            typedValue,
            true
        )
        foreground = ContextCompat.getDrawable(context, typedValue.resourceId)

        isClickable = true
        isFocusable = true

        val height = context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.clickable_item_default_size)
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, height)

        val typedArray = context.obtainStyledAttributes(attrs, com.calmperson.cellular_field_fragment.R.styleable.TwoLineListItem)
        try {
            binding.titleTextView.text = typedArray.getString(com.calmperson.cellular_field_fragment.R.styleable.TwoLineListItem_twoLineListItem_title)
            binding.contentTextView.text = typedArray.getString(com.calmperson.cellular_field_fragment.R.styleable.TwoLineListItem_twoLineListItem_content)
        } finally {
            typedArray.recycle()
        }

        val top = context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.spacing_xs)
        val bottom = context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.spacing_xs)
        val start = context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.spacing_m)
        val end = context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.spacing_m)
        setPadding(start, top, end, bottom)
    }

    fun settwoLineListItem_title(label: String?) {
        binding.titleTextView.text = label
    }

    fun setTwoLineListItem_content(value: String?) {
        binding.contentTextView.text = value
    }
}