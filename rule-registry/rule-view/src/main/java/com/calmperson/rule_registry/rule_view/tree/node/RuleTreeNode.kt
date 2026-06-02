package com.calmperson.rule_registry.rule_view.tree.node

import androidx.annotation.DrawableRes
import java.util.UUID
import kotlin.Float
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min

@JvmInline
internal value class DomainId(val value: UUID)
@JvmInline
internal value class InstanceId(val value: UUID)

internal open class RuleTreeNode(
    val domainId: DomainId,
    val instanceId: InstanceId,
    val type: RuleTreeNodeType,

    val width: Float,
    val height: Float,
    val level: Float,

    val backgroundColor: Int?,
    val onBackgroundColor: Int?,

    val text: String?,
    @get:DrawableRes val drawableResId: Int?,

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

    data class Bounds(var left: Float, var top: Float, var right: Float, var bottom: Float)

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

    open val points = FloatArray(8)

    open fun getPoints(nodes: Map<InstanceId, RuleTreeNode>): FloatArray = points

    open fun copy(): RuleTreeNode = RuleTreeNode(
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
        isClickable = isClickable,
        localPressedX = localPressedX,
        localPressedY = localPressedY
    )


    private val bounds = Bounds(0f, 0f, 0f, 0f)

    fun computeBounds(points: FloatArray): Bounds {
        var left = Float.MAX_VALUE
        var top = Float.MAX_VALUE
        var right = Float.MIN_VALUE
        var bottom = Float.MIN_VALUE

        val size = points.size
        for (i in 0 until size - 1 step 2) {
            val x = points[i]
            val y = points[i + 1]
            left = min(left, x)
            top = min(top, y)
            right = max(right, x)
            bottom = max(bottom, y)
        }

        bounds.left = left
        bounds.top = top
        bounds.right = right
        bounds.bottom = bottom

        return bounds
    }

    fun getDistanceScaling(to: RuleTreeNode): Float {
        val d = to.scaledLevel - this.scaledLevel
        val k = 0.1f
        return exp(-k * d)
    }

    fun getAlpha(): Int = (alpha * 255f).toInt()

    fun calculateLevelScale(oldLevel: Float): Float {
        return if (level != 0f) oldLevel / level else 0f
    }

    fun setPressPoint(worldX: Float, worldY: Float) {
        localPressedX = worldX - x
        localPressedY = worldY - y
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

}
