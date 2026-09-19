package com.calmperson.rule_registry.rule_view_fragment.impl.panel.rule_editor

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.widget.LinearLayout
import com.calmperson.cellular_engine.rule.compiler.api.RuleDiagnostic
import com.calmperson.resources.utils.Utils.getColorFromAttr
import com.calmperson.rule_registry.rule_view_fragment.impl.databinding.RuleEditorLogPanelBinding

@SuppressLint("ClickableViewAccessibility")
class RuleEditorLogPanel @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : LinearLayout(context, attrs) {

    private val binding = RuleEditorLogPanelBinding.inflate(LayoutInflater.from(context), this)

    private var minHeightPx = 0
    private var maxHeightPx = 0

    private var initialY = 0f
    private var initialHeight = 0

    init {
        orientation = VERTICAL

        val colorErrorContainer = context.getColorFromAttr(com.google.android.material.R.attr.colorErrorContainer)
        val colorOnErrorContainer = context.getColorFromAttr(com.google.android.material.R.attr.colorOnErrorContainer)

        setBackgroundColor(colorErrorContainer)
        binding.dragHandle.setBackgroundColor(colorErrorContainer)
        binding.errorLog.setTextColor(colorOnErrorContainer)

        binding.dragHandle.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialY = event.rawY
                    initialHeight = height

                    minHeightPx = binding.dragHandle.height
                    if (parent is View) {
                        maxHeightPx = ((parent as View).height * 0.8).toInt()
                    }

                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val deltaY = initialY - event.rawY
                    val newHeight = (initialHeight + deltaY).toInt()

                    val clampedHeight = newHeight.coerceIn(minHeightPx, maxHeightPx)

                    val params = layoutParams
                    params.height = clampedHeight
                    layoutParams = params

                    true
                }
                else -> false
            }
        }
    }

    fun update(diagnostic: List<RuleDiagnostic>) {
        binding.errorLog.text = diagnostic.joinToString(
            separator = "\n",
            transform = RuleDiagnostic::toString
        )
    }

}