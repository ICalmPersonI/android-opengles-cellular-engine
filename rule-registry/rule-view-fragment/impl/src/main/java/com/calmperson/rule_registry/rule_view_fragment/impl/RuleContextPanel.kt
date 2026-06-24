package com.calmperson.rule_registry.rule_view_fragment.impl

import android.content.Context
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.widget.LinearLayout
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.core.view.setPadding
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleContextPanelBinding
import com.google.android.material.R

class RuleContextPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private val binding = RuleContextPanelBinding.inflate(LayoutInflater.from(context), this)

    private var nodeMaxLimit = 0

    init {
        orientation = HORIZONTAL

        val padding = context.resources.getDimension(com.calmperson.resources.R.dimen.spacing_surface).toInt()
        setPadding(padding)

        setBackgroundColor(context.getColorFromAttr(R.attr.colorSurface))
    }

    fun setName(name: String) {
        binding.textInputEditText.setText(name)
    }

    fun setCurrNodeCount(count: Int) {
        val text = context.getString(com.calmperson.resources.R.string.nodes, count, nodeMaxLimit)
        binding.nodeCount.text = text
    }

    fun setNodeMaxLimit(limit: Int) {
        this.nodeMaxLimit = limit
    }


    @ColorInt
    private fun Context.getColorFromAttr(@AttrRes attr: Int): Int {
        val typedValue = TypedValue()
        theme.resolveAttribute(attr, typedValue, true)
        return typedValue.data
    }
}