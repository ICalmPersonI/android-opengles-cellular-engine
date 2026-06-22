package com.calmperson.rule_registry.rule_view.tree.node

internal class RuleTreeEndNode(
    domainId: Long,
    index: Int,
) : RuleTreeNode(
    domainId = domainId,
    index = index,
    type = RuleTreeNodeType.EndBranchNode(),

    level = 0f,

    textResId = NO_RES,
    textArgs = null,
    textWidth = 0f,

    contentDescriptionResId =  NO_RES,
    contentDescriptionArgs = null,

    drawableResId =  NO_RES,

    hasBackgroundColor = false,

    width = 0f,
    height = 0f,

    x = 0f,
    y = 0f,

    padding = 0f,

    scaleWidth = 0f,
    scaleHeight = 0f,
    scaleLevel = 0f,

    alpha = 0f,
    isVisible = false,

    isClickable = false,
    localPressedX = 0f,
    localPressedY = 0f,

    isPressed = false,
    rippleProgress = 0f
) {
    override fun copy(): RuleTreeEndNode = RuleTreeEndNode(
        domainId = domainId,
        index = index
    )
}