package com.calmperson.rule_registry.rule_view_fragment.impl.panel

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import com.calmperson.resources.R
import androidx.core.content.res.ResourcesCompat
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleValidationStatusPanelBinding

class RuleValidationStatusPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private val binding = RuleValidationStatusPanelBinding.inflate(LayoutInflater.from(context), this)

    val primary = context.getColorFromAttr(com.google.android.material.R.attr.colorPrimarySurface)
    val onPrimary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnPrimarySurface)

    val error = context.getColorFromAttr(com.google.android.material.R.attr.colorErrorContainer)
    val onError = context.getColorFromAttr(com.google.android.material.R.attr.colorOnErrorContainer)

    init {
    }

    fun setState(isValid: Boolean) {

        if (isValid) {
            setBackgroundColor(primary)
            val drawable = ResourcesCompat.getDrawable(resources, R.drawable.success, null) ?: throw IllegalStateException()
            drawable.mutate()
            drawable.setTint(onPrimary)
            binding.statusIcon.setImageDrawable(drawable)
            binding.statusText.text = resources.getString(R.string.rule_is_valid)
            binding.statusText.setTextColor(onPrimary)
        } else {
            setBackgroundColor(error)
            val drawable = ResourcesCompat.getDrawable(resources, R.drawable.error, null) ?: throw IllegalStateException()
            drawable.mutate()
            drawable.setTint(onError)
            binding.statusIcon.setImageDrawable(drawable)
            binding.statusText.text = resources.getString(R.string.rule_is_invalid)
            binding.statusText.setTextColor(onError)
        }
    }

    @ColorInt
    private fun Context.getColorFromAttr(@AttrRes attr: Int): Int {
        val typedValue = TypedValue()
        theme.resolveAttribute(attr, typedValue, true)
        return typedValue.data
    }

}