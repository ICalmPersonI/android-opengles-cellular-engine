package com.calmperson.rule_registry.rule_view

import android.content.Context
import android.util.TypedValue
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.ConditionNodeBody
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.ConditionNodeElseBranchRoot
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.ConditionNodePrefix
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.ConditionNodeThenBranchRoot
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.IconButtonNode
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.RootBody
import java.util.UUID

class ColorManager(context: Context) {

    private val primary = context.getColorFromAttr(com.google.android.material.R.attr.colorPrimarySurface)
    private val secondary = context.getColorFromAttr(com.google.android.material.R.attr.colorSecondary)
    private val tertiary = context.getColorFromAttr(com.google.android.material.R.attr.colorTertiary)

    private val onPrimary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnPrimarySurface)
    private val onSecondary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnSecondary)
    private val onTertiary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnTertiary)

    val rippleColor = context.getColorFromAttr(android.R.attr.colorControlHighlight)

    fun getBackgroundColor(type: RuleTreeNodeType, uuid: UUID): Int = when (type) {
        is RootBody -> primary
        is IconButtonNode -> primary
        is ConditionNodeBody -> tertiary
        is ConditionNodePrefix -> tertiary
        is ConditionNodeThenBranchRoot -> tertiary
        is ConditionNodeElseBranchRoot -> tertiary
        else -> generateUuIdShadedPalette(secondary, uuid)
    }

    fun getOnBackgroundColor(type: RuleTreeNodeType): Int = when (type) {
        is RootBody -> onPrimary
        is IconButtonNode -> onPrimary
        is ConditionNodeBody -> onTertiary
        is ConditionNodePrefix -> onTertiary
        is ConditionNodeThenBranchRoot -> onTertiary
        is ConditionNodeElseBranchRoot -> onTertiary
        else -> onSecondary
    }

    private val hsl = FloatArray(3)
    private val contrastSteps = floatArrayOf(0f, 30f, 60f, 90f, 120f)
    private fun generateUuIdShadedPalette(baseColor: Int, uuid: UUID): Int {
        ColorUtils.colorToHSL(baseColor, hsl)

        val step = contrastSteps[
            (uuid.hashCode().toUInt().toInt() and Int.MAX_VALUE) % contrastSteps.size
        ]

        return ColorUtils.HSLToColor(
            floatArrayOf(
                (hsl[0] + step) % 360f,
                hsl[1],
                hsl[2]
            )
        )
    }

    @ColorInt
    private fun Context.getColorFromAttr(@AttrRes attr: Int): Int {
        val typedValue = TypedValue()
        theme.resolveAttribute(attr, typedValue, true)
        return typedValue.data
    }

}