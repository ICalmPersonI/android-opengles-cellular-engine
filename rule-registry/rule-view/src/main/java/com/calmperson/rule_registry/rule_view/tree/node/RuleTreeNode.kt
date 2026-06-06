package com.calmperson.rule_registry.rule_view.tree.node

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import kotlin.Float
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min


open class RuleTreeNode(
    val domainId: DomainId,
    val instanceId: InstanceId,

    val type: RuleTreeNodeType,

    val level: Float,

    @get:StringRes val textResId: Int?,
    val textArgs: Any?,

    @get:StringRes val contentDescriptionResId: Int?,
    val contentDescriptionArgs: Any?,

    @get:DrawableRes val drawableResId: Int?,

    val hasBackgroundColor: Boolean,

    var width: Float = 0f,
    var height: Float = 0f,

    var x: Float = 0f,
    var y: Float = 0f,

    var padding: Float = 0f,

    var scaleWidth: Float = 1f,
    var scaleHeight: Float = 1f,
    var scaleLevel: Float = 1f,

    var alpha: Float = 1f,
    var isVisible: Boolean = true,

    var isClickable: Boolean = true,
    var localPressedX: Float = 0f,
    var localPressedY: Float = 0f,

    var isPressed: Boolean = false,
    var rippleProgress: Float = 0f,
) {

    interface Bounds {
        val left: Float
        val top: Float
        val right: Float
        val bottom: Float

        val width: Float
        val height: Float
    }

    private data class BoundsImpl(
        var _left: Float, var _top: Float,
        var _right: Float, var _bottom: Float
    ) : Bounds {

        override val left: Float
            get() = _left
        override val top: Float
            get() = _top
        override val right: Float
            get() = _right
        override val bottom: Float
            get() = _bottom

        override val width: Float
            get() = _right - _left
        override val height: Float
            get() = _bottom - _top
    }

    protected open val _points = MutableList(8) { _ -> 0f }
    val points: List<Float>
        get() = _points

    private val _bounds: BoundsImpl = BoundsImpl(0f, 0f, 0f, 0f)
    val bounds: Bounds
        get() = _bounds

    val centerX: Float
        get() = x + (width + padding + padding) / 2f
    val centerY: Float
        get() = y + (height + padding + padding) / 2f

    val scaledWidth: Float
        get() = (width + padding + padding) * scaleWidth
    val scaledHeight: Float
        get() = (height + padding + padding) * scaleHeight

    val scaledLevel: Float
        get() = level * scaleLevel

    open fun computePoints(nodes: Map<InstanceId, RuleTreeNode>) {
        _points[0] = x
        _points[1] = y

        _points[2] = x + scaledWidth
        _points[3] = y

        _points[4] = x + scaledWidth
        _points[5] = y + scaledHeight

        _points[6] = x
        _points[7] = y + scaledHeight
    }

    fun computeBounds() {
        var left = Float.MAX_VALUE
        var top = Float.MAX_VALUE
        var right = Float.MIN_VALUE
        var bottom = Float.MIN_VALUE

        val size = _points.size
        for (i in 0 until size - 1 step 2) {
            val x = _points[i]
            val y = _points[i + 1]
            left = min(left, x)
            top = min(top, y)
            right = max(right, x)
            bottom = max(bottom, y)
        }

        _bounds._left = left
        _bounds._top = top
        _bounds._right = right
        _bounds._bottom = bottom
    }

    fun getAlphaAsInt(): Int = (alpha * 255f).toInt()

    fun setPressPoint(worldX: Float, worldY: Float) {
        localPressedX = worldX - x
        localPressedY = worldY - y
    }

    fun computeExponentialLevelWeightTo(to: RuleTreeNode): Float {
        val d = to.scaledLevel - this.scaledLevel
        val k = 0.1f
        return exp(-k * d)
    }

    fun levelRatioFrom(from: RuleTreeNode): Float {
        return if (level != 0f) from.level / level else 0f
    }

    fun applyTo(node: RuleTreeNode) {
        node.padding = this.padding
        node.scaleWidth = this.scaleWidth
        node.scaleHeight = this.scaleHeight
        node.scaleLevel = this.scaleLevel
        node.alpha = this.alpha
        node.isVisible = this.isVisible
        node.isPressed = this.isPressed
        node.isClickable = this.isClickable
        node.localPressedX = this.localPressedX
        node.localPressedY = this.localPressedY
        node.rippleProgress = this.rippleProgress
    }

    open fun copy(): RuleTreeNode = RuleTreeNode(
        domainId = domainId,
        instanceId = instanceId,
        type = type,

        width = width,
        height = height,
        level = level,

        textResId = textResId,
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
    )

}
