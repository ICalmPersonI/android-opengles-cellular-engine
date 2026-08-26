package com.calmperson.rule_registry.rule_view.tree.node

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.calmperson.rule_registry.rule_view.tree.node.group.LazyRef
import it.unimi.dsi.fastutil.objects.ObjectList
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
internal class RuleTreeConditionNode(
    id: Uuid,
    index: Int,
    type: RuleTreeNodeType,
    level: Float,

    @set:StringRes textResId: Int = NO_RES,
    textArgs: Any? = null,
    @set:StringRes contentDescriptionResId: Int = NO_RES,
    contentDescriptionArgs: Any? = null,
    @set:DrawableRes drawableResId: Int = NO_RES,

    hasBackgroundColor: Boolean = true,
    isLeftRounded: Boolean = false,
    isRightRounded: Boolean = false,
    isVisible: Boolean = true,
    isValid: Boolean = true,

    x: Float = 0f,
    y: Float = 0f,
    width: Float = 0f,
    height: Float = 0f,
    padding: Float = 0f,
    textWidth: Float = 0f,

    scaleWidth: Float = 1f,
    scaleLevel: Float = 1f,
    invalidHighlightProgress: Float = 0f,
    alpha: Float = 1f,

    isClickable: Boolean = true,
    isPressed: Boolean = false,
    localPressedX: Float = 0f,
    localPressedY: Float = 0f,
    rippleProgress: Float = 0f,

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
    contentDescriptionResId = contentDescriptionResId,
    contentDescriptionArgs = contentDescriptionArgs,
    drawableResId = drawableResId,

    hasBackgroundColor = hasBackgroundColor,
    isLeftRounded = isLeftRounded,
    isRightRounded = isRightRounded,
    isVisible = isVisible,
    isValid = isValid,

    x = x,
    y = y,
    width = width,
    height = height,
    padding = padding,
    textWidth = textWidth,

    scaleWidth = scaleWidth,
    scaleLevel = scaleLevel,
    invalidHighlightProgress = invalidHighlightProgress,
    alpha = alpha,

    isClickable = isClickable,
    isPressed = isPressed,
    localPressedX = localPressedX,
    localPressedY = localPressedY,
    rippleProgress = rippleProgress,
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
        bounds.right = (_thenBranchRoot.x + _thenBranchRoot.width + _thenBranchRoot.padding + _thenBranchRoot.padding) * invalidHighlightProgress
        bounds.bottom = _elseBranchRoot.y + _elseBranchRoot.height + _elseBranchRoot.padding + _elseBranchRoot.padding

        return bounds
    }


    override fun copy(): RuleTreeConditionNode = RuleTreeConditionNode(
        id = id,
        index = index,
        type = type,
        level = level,

        textResId = textResId,
        textArgs = textArgs,
        contentDescriptionResId = contentDescriptionResId,
        contentDescriptionArgs = contentDescriptionArgs,
        drawableResId = drawableResId,

        hasBackgroundColor = hasBackgroundColor,
        isLeftRounded = isLeftRounded,
        isRightRounded = isRightRounded,
        isVisible = isVisible,
        isValid = isValid,

        x = x,
        y = y,
        width = width,
        height = height,
        padding = padding,
        textWidth = textWidth,

        scaleWidth = scaleWidth,
        scaleLevel = scaleLevel,
        invalidHighlightProgress = invalidHighlightProgress,
        alpha = alpha,

        isClickable = isClickable,
        isPressed = isPressed,
        localPressedX = localPressedX,
        localPressedY = localPressedY,
        rippleProgress = rippleProgress,

        prefixNodeIndex = prefixNodeIndex.copy(),
        thenBranchRootNodeIndex = thenBranchRootNodeIndex.copy(),
        elseBranchRootNodeIndex = elseBranchRootNodeIndex.copy()
    )

}