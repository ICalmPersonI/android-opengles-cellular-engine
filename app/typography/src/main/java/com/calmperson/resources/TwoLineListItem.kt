package com.calmperson.resources

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.core.content.ContextCompat
import com.calmperson.resources.databinding.TwoLineListItemBinding

class TwoLineListItem @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {
    private val binding = TwoLineListItemBinding.inflate(LayoutInflater.from(context), this)

    init {
        orientation = VERTICAL

        val typedValue = TypedValue()
        context.theme.resolveAttribute(
            android.R.attr.selectableItemBackground,
            typedValue,
            true
        )
        foreground = ContextCompat.getDrawable(context, typedValue.resourceId)

        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.TwoLineListItem)
        try {
            binding.titleTextView.text = typedArray.getString(R.styleable.TwoLineListItem_twoLineListItem_title)
            binding.contentTextView.text = typedArray.getString(R.styleable.TwoLineListItem_twoLineListItem_content)
        } finally {
            typedArray.recycle()
        }

        val top = context.resources.getDimensionPixelSize(R.dimen.spacing_xs)
        val bottom = context.resources.getDimensionPixelSize(R.dimen.spacing_xs)
        val start = context.resources.getDimensionPixelSize(R.dimen.spacing_m)
        val end = context.resources.getDimensionPixelSize(R.dimen.spacing_m)
        setPadding(start, top, end, bottom)
    }

    fun setTwoLineListItem_title(label: String?) {
        binding.titleTextView.text = label
    }

    fun setTwoLineListItem_content(value: String?) {
        binding.contentTextView.text = value
    }
}