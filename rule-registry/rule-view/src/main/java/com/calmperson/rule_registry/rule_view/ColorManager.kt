package com.calmperson.rule_registry.rule_view

import android.content.Context
import android.util.TypedValue
import androidx.annotation.AttrRes
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType
import com.calmperson.rule_registry.rule_view.tree.node.RuleTreeNodeType.*

internal class ColorManager(context: Context) {

    val rippleColor = context.getColorFromAttr(android.R.attr.colorControlHighlight)
    val backgroundColor = context.getColorFromAttr(com.google.android.material.R.attr.colorSurface)

    val primary = context.getColorFromAttr(com.google.android.material.R.attr.colorPrimarySurface)
    val secondary = context.getColorFromAttr(com.google.android.material.R.attr.colorSecondary)
    val tertiary = context.getColorFromAttr(com.google.android.material.R.attr.colorTertiary)
    val error = context.getColorFromAttr(com.google.android.material.R.attr.colorErrorContainer)

    val onPrimary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnPrimarySurface)
    val onSecondary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnSecondary)
    val onTertiary = context.getColorFromAttr(com.google.android.material.R.attr.colorOnTertiary)
    val onError = context.getColorFromAttr(com.google.android.material.R.attr.colorOnErrorContainer)

    fun getBackgroundColor(type: RuleTreeNodeType, seed: Long): Int = when (type) {
        is RootBody -> primary
        is ShowErrorMessageButton -> error
        is IconButton -> primary
        is TextButton -> primary
        is ConditionBody -> tertiary
        is ConditionPrefix -> tertiary
        is ConditionThenBranchRoot -> tertiary
        is ConditionElseBranchRoot -> tertiary
        is ErrorMessage -> error
        else -> generateUuIdShadedPalette(secondary, seed)
    }

    fun getOnBackgroundColor(type: RuleTreeNodeType): Int = when (type) {
        is RootBody -> onPrimary
        is ShowErrorMessageButton -> onError
        is IconButton -> onPrimary
        is TextButton -> onPrimary
        is ConditionBody -> onTertiary
        is ConditionPrefix -> onTertiary
        is ConditionThenBranchRoot -> onTertiary
        is ConditionElseBranchRoot -> onTertiary
        is ErrorMessage -> onError
        else -> onSecondary
    }

    private val hsl = FloatArray(3)
    private val contrastSteps = floatArrayOf(0f, 30f, 60f, 90f, 120f)
    private fun generateUuIdShadedPalette(baseColor: Int, seed: Long): Int {
        ColorUtils.colorToHSL(baseColor, hsl)

        val step = contrastSteps[Math.floorMod(seed, contrastSteps.size)]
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