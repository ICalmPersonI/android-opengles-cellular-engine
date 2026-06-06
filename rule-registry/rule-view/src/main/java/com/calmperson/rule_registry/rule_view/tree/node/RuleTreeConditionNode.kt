package com.calmperson.rule_registry.rule_view.tree.node

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

internal class RuleTreeConditionNode(
    domainId: DomainId,
    instanceId: InstanceId,
    type: RuleTreeNodeType,

    level: Float,

    @StringRes textRedId: Int?,
    textArgs: Any?,

    @StringRes contentDescriptionResId: Int?,
    contentDescriptionArgs: Any?,

    @DrawableRes drawableResId: Int?,

    hasBackgroundColor: Boolean = true,

    x: Float = 0f,
    y: Float = 0f,

    padding: Float = 0f,

    scaleWidth: Float = 1f,
    scaleHeight: Float = 1f,
    scaleLevel: Float = 1f,

    alpha: Float = 1f,
    isVisible: Boolean = true,

    isPressed: Boolean = false,
    rippleProgress: Float = 0f,

    isClickable: Boolean = true,
    localPressedX: Float = 0f,
    localPressedY: Float = 0f,

    val prefixId: InstanceId,
    val thenBranchRootId: InstanceId,
    val elseBranchRootId: InstanceId
) : RuleTreeNode(
    domainId = domainId,
    instanceId = instanceId,
    type = type,
    level = level,

    textResId = textRedId,
    textArgs = textArgs,

    contentDescriptionResId = contentDescriptionResId,
    contentDescriptionArgs = contentDescriptionArgs,

    drawableResId = drawableResId,

    hasBackgroundColor = hasBackgroundColor,

    x = x,
    y = y,

    padding = padding,

    scaleWidth = scaleWidth,
    scaleHeight = scaleHeight,
    scaleLevel = scaleLevel,

    alpha = alpha,
    isVisible = isVisible,

    isClickable = isClickable,
    localPressedX = localPressedX,
    localPressedY = localPressedY,

    isPressed = isPressed,
    rippleProgress = rippleProgress
) {

    override val _points = MutableList(24) { _ -> 0f }

    override fun computePoints(nodes: Map<InstanceId, RuleTreeNode>) {
        val prefix = nodes[prefixId]!!
        val condition = nodes[instanceId]!!
        val thenBranchRoot = nodes[thenBranchRootId]!!
        val elseBranchRoot = nodes[elseBranchRootId]!!

        _points[0] = prefix.x
        _points[1] = prefix.y

        _points[2] = thenBranchRoot.x + thenBranchRoot.scaledWidth
        _points[3] = thenBranchRoot.y

        _points[4] = thenBranchRoot.x + thenBranchRoot.scaledWidth
        _points[5] = thenBranchRoot.y + thenBranchRoot.scaledHeight

        _points[6] = thenBranchRoot.x
        _points[7] = thenBranchRoot.y + thenBranchRoot.scaledHeight

        _points[8] = elseBranchRoot.x
        _points[9] = elseBranchRoot.y

        _points[10] = elseBranchRoot.x + elseBranchRoot.scaledWidth
        _points[11] = elseBranchRoot.y

        _points[12] = elseBranchRoot.x + elseBranchRoot.scaledWidth
        _points[13] = elseBranchRoot.y + elseBranchRoot.scaledHeight

        _points[14] = elseBranchRoot.x
        _points[15] = elseBranchRoot.y + elseBranchRoot.scaledHeight

        val scaleFactor = condition.computeExponentialLevelWeightTo(to = elseBranchRoot)
        _points[16] = condition.x + condition.scaledWidth * (scaleFactor)
        _points[17] = elseBranchRoot.y + elseBranchRoot.scaledHeight

        _points[18] = condition.x
        _points[19] = condition.y + condition.scaledHeight

        _points[20] = prefix.x
        _points[21] = prefix.y + prefix.scaledHeight

        _points[22] = prefix.x
        _points[23] = prefix.y
    }

    override fun copy(): RuleTreeConditionNode = RuleTreeConditionNode(
        domainId = domainId,
        instanceId = instanceId,
        type = type,

        level = level,

        textRedId = textResId,
        textArgs = textArgs,

        contentDescriptionResId = contentDescriptionResId,
        contentDescriptionArgs = contentDescriptionArgs,

        drawableResId = drawableResId,

        x = x,
        y = y,

        padding = padding,

        scaleWidth = scaleWidth,
        scaleHeight = scaleHeight,
        scaleLevel = scaleLevel,

        alpha = alpha,
        isVisible = isVisible,

        isClickable = isClickable,
        localPressedX = localPressedX,
        localPressedY = localPressedY,

        isPressed = isPressed,
        rippleProgress = rippleProgress,

        prefixId = prefixId,
        thenBranchRootId = thenBranchRootId,
        elseBranchRootId = elseBranchRootId
    )

}