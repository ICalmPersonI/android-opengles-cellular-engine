package com.calmperson.rule_registry.rule_view.tree.node

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class RuleTreeEndNode(
    id: Uuid,
    index: Int,
) : RuleTreeNode(
    id = id,

    index = index,
    type = RuleTreeNodeType.EndBranch,

    level = 0f,

    textResId = NO_RES,
    textArgs = null,
    textWidth = 0f,

    contentDescriptionResId = NO_RES,
    contentDescriptionArgs = null,

    drawableResId = NO_RES,

    hasBackgroundColor = false,

    width = 0f,
    height = 0f,

    x = 0f,
    y = 0f,

    padding = 0f,

    scaleWidth = 0f,
    scaleLevel = 0f,

    alpha = 0f,

    isClickable = false,
    localPressedX = 0f,
    localPressedY = 0f,

    isPressed = false,
    rippleProgress = 0f
) {
    override fun copy(): RuleTreeEndNode = RuleTreeEndNode(
        id = id,
        index = index
    )
}