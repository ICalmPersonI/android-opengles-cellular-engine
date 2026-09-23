package com.calmperson.rule_registry.rule_view_fragment.impl.panel.suggestion

import android.content.Context
import android.transition.Fade
import android.transition.TransitionManager
import android.transition.TransitionSet
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.calmperson.cellular_engine.rule.compiler.api.RuleSuggestion
import com.calmperson.resources.R
import com.calmperson.resources.utils.Utils.getColorFromAttr
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.SuggestionPanelBinding

class SuggestionPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs)  {

    private val transitionSet = TransitionSet().apply {
        addTransition(Fade())
        duration = 200L
    }

    private val binding = SuggestionPanelBinding.inflate(LayoutInflater.from(context), this)

    private val adapter = SuggestionPanelRecyclerViewAdapter { }

    init {
        binding.suggestionTokensRecyclerView.adapter = adapter
        setBackgroundColor(context.getColorFromAttr(com.google.android.material.R.attr.colorSurface))

        val dividerItemDecoration = DividerItemDecoration(context, LinearLayoutManager.HORIZONTAL)
        binding.suggestionTokensRecyclerView.addItemDecoration(dividerItemDecoration)
    }

    fun update(suggestion: RuleSuggestion?) {
        TransitionManager.beginDelayedTransition(this, transitionSet)
        binding.suggestion.visibility = GONE
        binding.enterColorSuggestionButton.visibility = GONE
        binding.suggestionTokensRecyclerView.visibility = GONE

        when (suggestion) {
            RuleSuggestion.EnterInteger,
            RuleSuggestion.EnterDefinitionName,
            RuleSuggestion.EnterStateName,
            RuleSuggestion.EnterStructFieldName -> {
                binding.suggestion.visibility = VISIBLE
                val textRes = when (suggestion) {
                    RuleSuggestion.EnterInteger -> R.string.enter_integer
                    RuleSuggestion.EnterDefinitionName -> R.string.enter_definition_name
                    RuleSuggestion.EnterStateName -> R.string.enter_state_name
                    RuleSuggestion.EnterStructFieldName -> R.string.enter_field_name
                    else -> throw IllegalStateException()
                }
                binding.suggestion.setText(textRes)
            }

            RuleSuggestion.EnterColor -> {
                binding.enterColorSuggestionButton.visibility = VISIBLE
            }

            is RuleSuggestion.Tokens -> {
                binding.suggestionTokensRecyclerView.visibility = VISIBLE
                adapter.submitList(suggestion.list)
            }

            else -> { }
        }

    }

    fun setOnItemClickListener(listener: (String) -> Unit) {
        adapter.onItemClickListener = listener
    }

    fun setOnEnterColorSuggestionClick(listener: OnClickListener) {
        binding.enterColorSuggestionButton.setOnClickListener(listener)
    }
}