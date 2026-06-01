package com.calmperson.rule_builder_fragment.rule_tree_view.tree.node

class RuleTreeConditionNode(
    domainId: DomainId,
    instanceId: InstanceId,
    type: RuleTreeNodeType,

    width: Float,
    height: Float,
    level: Float,

    backgroundColor: Int?,
    onBackgroundColor: Int?,

    text: String?,
    drawableResId: Int?,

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
    width = width,
    height = height,
    level = level,
    backgroundColor = backgroundColor,
    onBackgroundColor = onBackgroundColor,
    text = text,
    drawableResId = drawableResId,
    x = x,
    y = y,
    padding = padding,
    scaleWidth = scaleWidth,
    scaleHeight = scaleHeight,
    scaleLevel = scaleLevel,
    alpha = alpha,
    isVisible = isVisible,
    isPressed = isPressed,
    rippleProgress = rippleProgress,
    isClickable = isClickable,
    localPressedX = localPressedX,
    localPressedY = localPressedY,
) {

    override val points = FloatArray(24)

    override fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray {
        val prefix = nodes[prefixId]!!
        val condition = nodes[this.instanceId]!!
        val thenBranchRoot = nodes[thenBranchRootId]!!
        val elseBranchRoot = nodes[elseBranchRootId]!!

        points[0] = prefix.x
        points[1] = prefix.y

        points[2] = thenBranchRoot.x + thenBranchRoot.scaledWidth
        points[3] = thenBranchRoot.y

        points[4] = thenBranchRoot.x + thenBranchRoot.scaledWidth
        points[5] = thenBranchRoot.y + thenBranchRoot.scaledHeight

        points[6] = thenBranchRoot.x
        points[7] = thenBranchRoot.y + thenBranchRoot.scaledHeight

        points[8] = elseBranchRoot.x
        points[9] = elseBranchRoot.y

        points[10] = elseBranchRoot.x + elseBranchRoot.scaledWidth
        points[11] = elseBranchRoot.y

        points[12] = elseBranchRoot.x + elseBranchRoot.scaledWidth
        points[13] = elseBranchRoot.y + elseBranchRoot.scaledHeight

        points[14] = elseBranchRoot.x
        points[15] = elseBranchRoot.y + elseBranchRoot.scaledHeight

        val scaleFactor = condition.getDistanceScaling(to = elseBranchRoot)
        points[16] = condition.x + condition.scaledWidth * (scaleFactor)
        points[17] = elseBranchRoot.y + elseBranchRoot.scaledHeight

        points[18] = condition.x
        points[19] = condition.y + condition.scaledHeight

        points[20] = prefix.x
        points[21] = prefix.y + prefix.scaledHeight

        points[22] = prefix.x
        points[23] = prefix.y

        return points
    }

    override fun copy(): RuleTreeConditionNode = RuleTreeConditionNode(
        domainId = domainId,
        instanceId = instanceId,
        type = type,
        width = width,
        height = height,
        level = level,
        backgroundColor = backgroundColor,
        onBackgroundColor = onBackgroundColor,
        text = text,
        drawableResId = drawableResId,
        x = x,
        y = y,
        padding = padding,
        scaleWidth = scaleWidth,
        scaleHeight = scaleHeight,
        scaleLevel = scaleLevel,
        alpha = alpha,
        isVisible = isVisible,
        isPressed = isPressed,
        rippleProgress = rippleProgress,
        isClickable = isClickable,
        localPressedX = localPressedX,
        localPressedY = localPressedY,
        prefixId = prefixId,
        thenBranchRootId = thenBranchRootId,
        elseBranchRootId = elseBranchRootId
    )

}