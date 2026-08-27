package com.calmperson.rule_registry.rule_view_fragment.impl.panel

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.setPadding
import com.calmperson.resources.R
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleContextPanelBinding

class RuleContextPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = RuleContextPanelBinding.inflate(LayoutInflater.from(context), this)

    init {
        val padding = resources.getDimensionPixelSize(R.dimen.spacing_2xs)
        setPadding(padding)
    }

    fun setRuleName(name: String) {
        binding.ruleName.text = name
    }

    fun setOnEditButtonClickListener(listener: OnClickListener) {
        binding.editButton.setOnClickListener(listener)
    }

    fun setOnOpenCellStateColorTableButton(listener: OnClickListener) {
        binding.openCellStateColorTableButton.setOnClickListener(listener)
    }

}