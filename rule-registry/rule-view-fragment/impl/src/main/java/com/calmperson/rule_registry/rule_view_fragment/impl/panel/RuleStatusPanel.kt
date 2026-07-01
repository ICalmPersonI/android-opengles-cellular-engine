package com.calmperson.rule_registry.rule_view_fragment.impl.panel

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.constraintlayout.widget.ConstraintLayout
import com.calmperson.resources.R
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.setPadding
import com.calmperson.rule_registry.rule_view_fragment.impl.RuleStatus
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleStatusPanelBinding

class RuleStatusPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = RuleStatusPanelBinding.inflate(LayoutInflater.from(context), this)

    private val primary = context.getColorFromAttr(com.google.android.material.R.attr.colorPrimarySurface)
    private val onPrimary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnPrimarySurface)

    private val error = context.getColorFromAttr(com.google.android.material.R.attr.colorErrorContainer)
    private val onError = context.getColorFromAttr(com.google.android.material.R.attr.colorOnErrorContainer)

    private val secondary = context.getColorFromAttr(com.google.android.material.R.attr.colorSecondary)
    private val onSecondary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnSecondary)

    init {
        val padding = resources.getDimensionPixelSize(R.dimen.spacing_2xs)
        setPadding(padding)
    }

    fun setState(status: RuleStatus) {
        val icon: Drawable
        val text: String
        val backgroundColor: Int
        val onBackgroundColor: Int

        when (status) {
            is RuleStatus.Valid -> {
                icon = ResourcesCompat.getDrawable(resources, R.drawable.success, null) ?: throw IllegalStateException()
                text = resources.getString(R.string.rule_is_valid)
                backgroundColor = primary
                onBackgroundColor = onPrimary
            }
            is RuleStatus.Invalid -> {
                icon = ResourcesCompat.getDrawable(resources, R.drawable.error, null) ?: throw IllegalStateException()
                text = resources.getString(R.string.rule_is_invalid)
                backgroundColor = error
                onBackgroundColor = onError
            }
            is RuleStatus.LimitReached -> {
                icon = ResourcesCompat.getDrawable(resources, R.drawable.minus_sign, null) ?: throw IllegalStateException()
                text = resources.getString(R.string.node_limit_was_reached)
                backgroundColor = secondary
                onBackgroundColor = onSecondary
            }
        }

        setBackgroundColor(backgroundColor)
        icon.mutate()
        icon.setTint(onBackgroundColor)
        binding.statusLeadingIcon.setImageDrawable(icon)
        binding.statusText.text = text
        binding.statusText.setTextColor(onBackgroundColor)
        binding.nodeCount.setTextColor(onBackgroundColor)

    }

    fun setCurrNodeCount(count: Int, maxLimit: Int) {
        val text = context.getString(R.string.nodes, count, maxLimit)
        binding.nodeCount.text = text
    }

    @ColorInt
    private fun Context.getColorFromAttr(@AttrRes attr: Int): Int {
        val typedValue = TypedValue()
        theme.resolveAttribute(attr, typedValue, true)
        return typedValue.data
    }

}