package com.calmperson.rule_registry.rule_view

import android.content.Context
import android.util.TypedValue
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType
import com.google.android.material.R

internal class ColorManager(context: Context) {

    val rippleColor = context.getColorFromAttr(android.R.attr.colorControlHighlight)
    val ruleSurfaceColor = context.getColorFromAttr(R.attr.colorSurfaceContainerLow)

    private val primary = context.getColorFromAttr(R.attr.colorPrimarySurface)
    private val secondary = context.getColorFromAttr(R.attr.colorSecondary)
    private val tertiary = context.getColorFromAttr(R.attr.colorTertiary)

    private val onPrimary = context.getColorFromAttr(R.attr.colorOnPrimarySurface)
    private val onSecondary = context.getColorFromAttr(R.attr.colorOnSecondary)
    private val onTertiary = context.getColorFromAttr(R.attr.colorOnTertiary)

    fun getBackgroundColor(type: RuleTreeNodeType, seed: Long): Int = when (type) {
        is RuleTreeNodeType.RootBody -> primary
        is RuleTreeNodeType.IconButtonNode -> primary
        is RuleTreeNodeType.ConditionNodeBody -> tertiary
        is RuleTreeNodeType.ConditionNodePrefix -> tertiary
        is RuleTreeNodeType.ConditionNodeThenBranchRoot -> tertiary
        is RuleTreeNodeType.ConditionNodeElseBranchRoot -> tertiary
        else -> generateUuIdShadedPalette(secondary, seed)
    }

    fun getOnBackgroundColor(type: RuleTreeNodeType): Int = when (type) {
        is RuleTreeNodeType.RootBody -> onPrimary
        is RuleTreeNodeType.IconButtonNode -> onPrimary
        is RuleTreeNodeType.ConditionNodeBody -> onTertiary
        is RuleTreeNodeType.ConditionNodePrefix -> onTertiary
        is RuleTreeNodeType.ConditionNodeThenBranchRoot -> onTertiary
        is RuleTreeNodeType.ConditionNodeElseBranchRoot -> onTertiary
        else -> onSecondary
    }

    private val hsl = FloatArray(3)
    private val contrastSteps = floatArrayOf(0f, 30f, 60f, 90f, 120f)
    private fun generateUuIdShadedPalette(baseColor: Int, seed: Long): Int {
        ColorUtils.colorToHSL(baseColor, hsl)

        val step = contrastSteps[Math.floorMod(seed, contrastSteps.size.toLong()).toInt()]
        hsl[0] = (hsl[0] + step) % 360f
        return ColorUtils.HSLToColor(hsl)
    }

    @ColorInt
    private fun Context.getColorFromAttr(@AttrRes attr: Int): Int {
        val typedValue = TypedValue()
        theme.resolveAttribute(attr, typedValue, true)
        return typedValue.data
    }

}