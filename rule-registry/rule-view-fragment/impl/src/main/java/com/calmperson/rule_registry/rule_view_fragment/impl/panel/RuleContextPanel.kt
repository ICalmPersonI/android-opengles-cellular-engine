package com.calmperson.rule_registry.rule_view_fragment.impl.panel

import android.content.Context
import android.text.InputFilter
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.inputmethod.EditorInfo
import android.widget.LinearLayout
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.core.view.setPadding
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleContextPanelBinding
import com.google.android.material.R

class RuleContextPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    companion object {
        private const val MAX_NAME_LENGTH = 50
    }

    private val binding = RuleContextPanelBinding.inflate(LayoutInflater.from(context), this)

    private var nodeMaxLimit = 0

    init {
        orientation = HORIZONTAL

        val padding = context.resources.getDimensionPixelSize(com.calmperson.resources.R.dimen.spacing_surface)
        setPadding(padding)

        setBackgroundColor(context.getColorFromAttr(R.attr.colorSurfaceContainer))

        binding.textInputLayout.isCounterEnabled = true
        binding.textInputLayout.counterMaxLength = MAX_NAME_LENGTH
        binding.textInputEditText.filters = arrayOf(InputFilter.LengthFilter(MAX_NAME_LENGTH))
    }

    fun setOnFocusChangeListener(listener: (String) -> Unit) {
        binding.textInputEditText.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                val finalString = binding.textInputEditText.text.toString()
                listener.invoke(finalString)
            }
        }

        binding.textInputEditText.setOnEditorActionListener { textView, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                val finalString = textView.text.toString()
                listener.invoke(finalString)
                binding.textInputEditText.clearFocus()
                return@setOnEditorActionListener true
            }
            false
        }
    }

    fun setName(name: String) {
        if (binding.textInputEditText.text.toString() == name) return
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