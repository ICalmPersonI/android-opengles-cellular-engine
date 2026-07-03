package com.calmperson.rule_registry.rule_view.tree.node

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.calmperson.rule_registry.rule_view.tree.node.group.LazyRef
import it.unimi.dsi.fastutil.objects.ObjectList

internal class RuleTreeConditionNode(
    id: Long,
    index: Int,
    type: RuleTreeNodeType,

    level: Float,

    @StringRes textResId: Int = NO_RES,
    textArgs: Any?,
    textWidth: Float = 0f,

    @StringRes contentDescriptionResId: Int = NO_RES,
    contentDescriptionArgs: Any?,

    @DrawableRes drawableResId: Int = NO_RES,

    hasBackgroundColor: Boolean = true,

    isValid: Boolean = true,
    scaleInvalidHighlightWidth: Float = 0f,
    scaleInvalidHighlightHeight: Float = 0f,

    width: Float = 0f,
    height: Float = 0f,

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

    isLeftRounded: Boolean = false,
    isRightRounded: Boolean = false,

    val prefixNodeIndex: LazyRef<Int>,
    val thenBranchRootNodeIndex: LazyRef<Int>,
    val elseBranchRootNodeIndex: LazyRef<Int>
) : RuleTreeNode(
    id = id,

    index = index,
    type = type,

    level = level,

    textResId = textResId,
    textArgs = textArgs,
    textWidth = textWidth,

    contentDescriptionResId = contentDescriptionResId,
    contentDescriptionArgs = contentDescriptionArgs,

    drawableResId = drawableResId,

    hasBackgroundColor = hasBackgroundColor,

    isValid = isValid,
    scaleInvalidHighlightWidth = scaleInvalidHighlightWidth,
    scaleInvalidHighlightHeight = scaleInvalidHighlightHeight,

    width = width,
    height = height,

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

    isLeftRounded = isLeftRounded,
    isRightRounded = isRightRounded
) {

    private lateinit var _prefix: RuleTreeNode
    val prefix: RuleTreeNode
        get() = _prefix

    private lateinit var _thenBranchRoot: RuleTreeNode
    val thenBranchRoot: RuleTreeNode
        get() = _thenBranchRoot

    private lateinit var _elseBranchRoot: RuleTreeNode
    val elseBranchRoot: RuleTreeNode
        get() = _elseBranchRoot

    fun init(nodes: ObjectList<RuleTreeNode>) {
        _prefix = nodes[prefixNodeIndex.get()]
        _thenBranchRoot = nodes[thenBranchRootNodeIndex.get()]
        _elseBranchRoot = nodes[elseBranchRootNodeIndex.get()]
    }

    override val points = FloatArray(24)

    override fun points(): FloatArray {
        points[0] = _prefix.x
        points[1] = _prefix.y

        points[2] = _thenBranchRoot.x + _thenBranchRoot.targetWidth
        points[3] = _thenBranchRoot.y

        points[4] = _thenBranchRoot.x + _thenBranchRoot.targetWidth
        points[5] = _thenBranchRoot.y + _thenBranchRoot.targetHeight

        points[6] = _thenBranchRoot.x
        points[7] = _thenBranchRoot.y + _thenBranchRoot.targetHeight

        points[8] = _elseBranchRoot.x
        points[9] = _elseBranchRoot.y

        points[10] = _elseBranchRoot.x + _elseBranchRoot.targetWidth
        points[11] = _elseBranchRoot.y

        points[12] = _elseBranchRoot.x + _elseBranchRoot.targetWidth
        points[13] = _elseBranchRoot.y + _elseBranchRoot.targetHeight

        points[14] = _elseBranchRoot.x
        points[15] = _elseBranchRoot.y + _elseBranchRoot.targetHeight

        val scaleFactor = computeExponentialLevelWeightTo(to = _elseBranchRoot)
        points[16] = x + targetWidth * (scaleFactor)
        points[17] = _elseBranchRoot.y + _elseBranchRoot.targetHeight

        points[18] = x
        points[19] = y + targetHeight

        points[20] = _prefix.x
        points[21] = _prefix.y + _prefix.targetHeight

        points[22] = _prefix.x
        points[23] = _prefix.y

        return points
    }

    override fun bounds(): Bounds {
        bounds.left = _prefix.x
        bounds.top = y
        bounds.right = _thenBranchRoot.x + _thenBranchRoot.targetWidth
        bounds.bottom = _elseBranchRoot.y + _elseBranchRoot.targetHeight

        return bounds
    }

    override fun invalidHighlightBounds(): Bounds {
        bounds.left = _prefix.x
        bounds.top = y
        bounds.right = (_thenBranchRoot.x + _thenBranchRoot.width + _thenBranchRoot.padding + _thenBranchRoot.padding) * scaleInvalidHighlightWidth
        bounds.bottom = (_elseBranchRoot.y + _elseBranchRoot.width + _elseBranchRoot.padding + _elseBranchRoot.padding) * scaleInvalidHighlightHeight

        return bounds
    }


    override fun copy(): RuleTreeConditionNode = RuleTreeConditionNode(
        id = id,

        index = index,
        type = type,

        level = level,

        textResId = textResId,
        textArgs = textArgs,
        textWidth = textWidth,

        contentDescriptionResId = contentDescriptionResId,
        contentDescriptionArgs = contentDescriptionArgs,

        drawableResId = drawableResId,

        hasBackgroundColor = hasBackgroundColor,

        isValid = isValid,
        scaleInvalidHighlightWidth = scaleInvalidHighlightWidth,
        scaleInvalidHighlightHeight = scaleInvalidHighlightHeight,

        width = width,
        height = height,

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

        isLeftRounded = isLeftRounded,
        isRightRounded = isRightRounded,

        prefixNodeIndex = prefixNodeIndex.copy(),
        thenBranchRootNodeIndex = thenBranchRootNodeIndex.copy(),
        elseBranchRootNodeIndex = elseBranchRootNodeIndex.copy()
    )

}